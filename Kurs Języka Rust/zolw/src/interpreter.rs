use crate::ast::{Command, Expr, Program};
use crate::turtle::{DrawOp, Turtle};
use std::collections::HashMap;

struct Procedure {
    params: Vec<String>,
    body: Vec<Command>,
}

pub struct Interpreter {
    turtle: Turtle,
    pub ops: Vec<DrawOp>,
    env: HashMap<String, f64>,
    strings: HashMap<String, String>,
    procs: HashMap<String, Procedure>,
}

impl Interpreter {
    pub fn new() -> Self {
        Self {
            turtle: Turtle::new(),
            ops: Vec::new(),
            env: HashMap::new(),
            strings: HashMap::new(),
            procs: HashMap::new(),
        }
    }

    pub fn run_program(&mut self, program: &Program) -> Result<(), String> {
        self.collect_procedures(&program.commands);
        self.exec_commands(&program.commands)
    }

    fn collect_procedures(&mut self, commands: &[Command]) {
        for command in commands {
            if let Command::To { name, params, body } = command {
                self.procs.insert(
                    name.to_lowercase(),
                    Procedure {
                        params: params.clone(),
                        body: body.clone(),
                    },
                );
            }
        }
    }

    fn exec_commands(&mut self, commands: &[Command]) -> Result<(), String> {
        for command in commands {
            if !matches!(command, Command::To { .. }) {
                self.exec_command(command)?;
            }
        }

        Ok(())
    }

    fn eval_number(&self, expr: &Expr) -> Result<f64, String> {
        match expr {
            Expr::Number(n) => Ok(*n),

            Expr::Var(name) => self.env
                .get(&name.to_lowercase())
                .copied()
                .ok_or_else(|| format!("Nieznana zmienna :{name}")),

            Expr::String(s) => s
                .parse()
                .map_err(|_| format!("Oczekiwano liczby, otrzymano {s}")),
        }
    }

    fn eval_string(&self, expr: &Expr) -> Result<String, String> {
        match expr {
            Expr::String(s) => Ok(s.clone()),

            Expr::Var(name) => self.strings
                .get(&name.to_lowercase())
                .cloned()
                .or_else(|| {
                    self.env
                        .get(&name.to_lowercase())
                        .map(ToString::to_string)
                })
                .ok_or_else(|| format!("Nieznana zmienna :{name}")),

            Expr::Number(n) => Ok(n.to_string()),
        }
    }

    fn exec_command(&mut self, command: &Command) -> Result<(), String> {
        match command {
            Command::Forward(expr) => {
                self.move_forward(self.eval_number(expr)?);
            }

            Command::Back(expr) => {
                self.move_forward(-self.eval_number(expr)?);
            }

            Command::Left(expr) => {
                self.turtle.heading += self.eval_number(expr)?;
            }

            Command::Right(expr) => {
                self.turtle.heading -= self.eval_number(expr)?;
            }

            Command::PenUp => self.turtle.pen_down = false,
            Command::PenDown => self.turtle.pen_down = true,

            Command::SetXY(ex, ey) => {
                let (x, y) = (self.eval_number(ex)?, self.eval_number(ey)?);
                self.move_to(x, y);
            }

            Command::Repeat(expr, body) => {
                let times = self.eval_number(expr)?.max(0.0) as usize;

                for _ in 0..times {
                    self.exec_commands(body)?;
                }
            }

            Command::Label(expr) => {
                let text = self.eval_string(expr)?;

                self.ops.push(DrawOp::Text {
                    x: self.turtle.x,
                    y: self.turtle.y,
                    text,
                });
            }

            Command::To { .. } => {}

            Command::Call { name, args } => {
                let proc = self.procs
                    .get(&name.to_lowercase())
                    .ok_or_else(|| format!("Nieznane polecenie {name}"))?;

                if proc.params.len() != args.len() {
                    return Err(format!(
                        "Nieprawidłowa liczba argumentów dla {name}"
                    ));
                }

                let params = proc.params.clone();
                let body = proc.body.clone();

                let values = args
                    .iter()
                    .map(|arg| self.eval_number(arg))
                    .collect::<Result<Vec<_>, _>>()?;

                let old = self.env.clone();

                for (param, value) in params.iter().zip(values) {
                    self.env.insert(param.clone(), value);
                }

                let result = self.exec_commands(&body);
                self.env = old;
                result?;
            }
        }

        Ok(())
    }

    fn move_to(&mut self, x: f64, y: f64) {
        let (sx, sy) = (self.turtle.x, self.turtle.y);

        if self.turtle.pen_down {
            self.ops.push(DrawOp::Line {
                x1: sx,
                y1: sy,
                x2: x,
                y2: y,
            });
        }

        self.turtle.x = x;
        self.turtle.y = y;
    }

    fn move_forward(&mut self, distance: f64) {
        let rad = self.turtle.heading.to_radians();
        let x = self.turtle.x + distance * rad.cos();
        let y = self.turtle.y + distance * rad.sin();

        self.move_to(x, y);
    }
}