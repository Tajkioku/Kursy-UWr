#[derive(Debug, Clone, Copy)]
pub struct Turtle {
    pub x: f64,
    pub y: f64,
    pub heading: f64, // w stopniach, 0 = w prawo, 90 = w górę
    pub pen_down: bool,
}

impl Turtle {
    pub fn new() -> Self {
        Turtle {
            x: 0.0,
            y: 0.0,
            heading: 0.0,
            pen_down: true,
        }
    }
}

#[derive(Debug, Clone)]
pub enum DrawOp {
    Line {
        x1: f64,
        y1: f64,
        x2: f64,
        y2: f64,
    },
    Text {
        x: f64,
        y: f64,
        text: String,
    },
}