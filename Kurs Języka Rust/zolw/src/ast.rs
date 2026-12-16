#[derive(Debug, Clone)]
pub enum Expr {
    Number(f64),
    String(String),
    Var(String),
}

#[derive(Debug, Clone)]
pub enum Command {
    Forward(Expr),
    Back(Expr),
    Left(Expr),
    Right(Expr),
    PenUp,
    PenDown,
    SetXY(Expr, Expr),
    Repeat(Expr, Vec<Command>),
    Label(Expr),
    To {
        name: String,
        params: Vec<String>,
        body: Vec<Command>,
    },
    Call {
        name: String,
        args: Vec<Expr>,
    },
}

#[derive(Debug, Clone)]
pub struct Program {
    pub commands: Vec<Command>,
}