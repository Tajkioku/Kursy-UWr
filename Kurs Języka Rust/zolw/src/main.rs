mod ast;
mod interpreter;
mod parser;
mod svg;
mod turtle;

use std::env;
use std::fs;

fn main() -> Result<(), Box<dyn std::error::Error>> {
    let mut args = env::args().skip(1);

    let input = args
        .next()
        .ok_or("Użycie: logo-rust <plik.logo> [wynik.svg]")?;

    let output = args
        .next()
        .unwrap_or_else(|| format!("{input}.svg"));

    let source = fs::read_to_string(input)?;
    let program = parser::parse(&source)?;

    let mut interpreter = interpreter::Interpreter::new();
    interpreter.run_program(&program)?;

    svg::save_svg(&interpreter.ops, &output)?;

    Ok(())
}