use crate::ast::{Command, Expr, Program};

#[derive(Debug, Clone, PartialEq)]
enum Token {
    Word(String),
    String(String),
    Number(f64),
    Variable(String),
    LeftBracket,
    RightBracket,
}

pub fn parse(source: &str) -> Result<Program, String> {
    let tokens = tokenize(source)?;
    let mut parser = Parser {
        tokens,
        index: 0,
        procedures: Vec::new(),
    };

    let commands = parser.commands(false)?;

    if parser.index != parser.tokens.len() {
        return Err("Nieoczekiwany token na końcu pliku".to_string());
    }

    Ok(Program { commands })
}

fn tokenize(source: &str) -> Result<Vec<Token>, String> {
    let mut tokens = Vec::new();
    let mut chars = source.chars().peekable();

    while let Some(ch) = chars.next() {
        match ch {
            c if c.is_whitespace() => {}

            ';' => {
                for rest in chars.by_ref() {
                    if rest == '\n' {
                        break;
                    }
                }
            }

            '[' => tokens.push(Token::LeftBracket),
            ']' => tokens.push(Token::RightBracket),

            '"' => {
                let mut value = String::new();

                while let Some(ch) = chars.next() {
                    if ch == '\\' {
                        value.push(chars.next().ok_or("Brak znaku po \\")?);
                    } else if ch.is_whitespace() || ch == '[' || ch == ']' {
                        return Err("Tekst ze spacjami zapisz jako \\ ".to_string());
                    } else {
                        value.push(ch);

                        if chars.peek().is_some_and(|next| {
                            next.is_whitespace() || *next == '[' || *next == ']'
                        }) {
                            break;
                        }
                    }
                }

                tokens.push(Token::String(value));
            }

            ':' => {
                let name = read_word(&mut chars, ch);

                if name.len() == 1 {
                    return Err("Brakuje nazwy zmiennej po :".to_string());
                }

                tokens.push(Token::Variable(name[1..].to_lowercase()));
            }

            c => {
                let text = read_word(&mut chars, c);

                if let Ok(number) = text.parse::<f64>() {
                    tokens.push(Token::Number(number));
                } else {
                    tokens.push(Token::Word(text.to_lowercase()));
                }
            }
        }
    }

    Ok(tokens)
}

fn read_word(
    chars: &mut std::iter::Peekable<std::str::Chars<'_>>,
    first: char,
) -> String {
    let mut word = String::from(first);

    while chars.peek().is_some_and(|ch| {
        !ch.is_whitespace() && !matches!(ch, '[' | ']' | ';')
    }) {
        word.push(chars.next().unwrap());
    }

    word
}

struct Parser {
    tokens: Vec<Token>,
    index: usize,
    procedures: Vec<(String, Vec<String>, Vec<Command>)>,
}

impl Parser {
    fn commands(&mut self, in_block: bool) -> Result<Vec<Command>, String> {
        let mut commands = Vec::new();

        loop {
            let Some(token) = self.tokens.get(self.index).cloned() else {
                if in_block {
                    return Err("Brakuje ]".to_string());
                }

                break;
            };

            if token == Token::RightBracket {
                if in_block {
                    self.index += 1;
                    break;
                }

                return Err("Nieoczekiwany ]".to_string());
            }

            let Token::Word(name) = token else {
                return Err(format!("Nieoczekiwany token {token:?}"));
            };

            self.index += 1;

            let command = match name.as_str() {
                "fd" | "forward" => Command::Forward(self.expr()?),
                "bk" | "back" => Command::Back(self.expr()?),
                "lt" | "left" => Command::Left(self.expr()?),
                "rt" | "right" => Command::Right(self.expr()?),
                "pu" | "penup" => Command::PenUp,
                "pd" | "pendown" => Command::PenDown,

                "setxy" => Command::SetXY(self.expr()?, self.expr()?),

                "repeat" => {
                    let count = self.expr()?;

                    if self.tokens.get(self.index)
                        != Some(&Token::LeftBracket)
                    {
                        return Err("REPEAT wymaga [instrukcji]".to_string());
                    }

                    self.index += 1;
                    Command::Repeat(count, self.commands(true)?)
                }

                "label" => Command::Label(self.expr()?),

                "to" => {
                    let procedure = self.tokens
                        .get(self.index)
                        .cloned()
                        .ok_or("Brakuje nazwy procedury")?;

                    self.index += 1;

                    let Token::Word(proc_name) = procedure else {
                        return Err("Niepoprawna nazwa procedury".to_string());
                    };

                    let mut params = Vec::new();

                    while let Some(Token::Variable(param)) =
                        self.tokens.get(self.index)
                    {
                        params.push(param.clone());
                        self.index += 1;
                    }

                    let body = self.commands(false)?;

                    self.procedures.push((
                        proc_name.clone(),
                        params.clone(),
                        body.clone(),
                    ));

                    Command::To {
                        name: proc_name,
                        params,
                        body,
                    }
                }

                "end" => {
                    if in_block {
                        return Err("END wewnątrz listy instrukcji".to_string());
                    } else {
                        break;
                    }
                }

                _ => {
                    let count = self.procedures
                        .iter()
                        .find(|(proc_name, _, _)| proc_name == &name)
                        .map_or(0, |(_, params, _)| params.len());

                    let mut args = Vec::new();

                    for _ in 0..count {
                        args.push(self.expr()?);
                    }

                    Command::Call { name, args }
                }
            };

            commands.push(command);
        }

        Ok(commands)
    }

    fn expr(&mut self) -> Result<Expr, String> {
        let token = self.tokens
            .get(self.index)
            .cloned()
            .ok_or("Brakuje argumentu polecenia")?;

        self.index += 1;

        match token {
            Token::Number(n) => Ok(Expr::Number(n)),
            Token::String(s) => Ok(Expr::String(s)),
            Token::Variable(name) => Ok(Expr::Var(name)),
            other => Err(format!("Niepoprawny argument {other:?}")),
        }
    }
}