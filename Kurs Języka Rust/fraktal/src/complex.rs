use std::ops::{Add, Sub, Mul, Div};

#[derive(Clone, Copy, Debug, PartialEq)]
pub struct Complex {
    pub re: f64,
    pub im: f64,
}

impl Complex {
    pub fn new(re: f64, im: f64) -> Self {
        Self { re, im }
    }

    /// |z|^2 = re^2 + im^2
    pub fn abs2(&self) -> f64 {
        self.re * self.re + self.im * self.im
    }

    /// |z|
    pub fn abs(&self) -> f64 {
        self.abs2().sqrt()
    }

    /// Sprzezenie: a + bi -> a - bi
    pub fn conj(&self) -> Self {
        Self {
            re: self.re,
            im: -self.im,
        }
    }
}

// z1 + z2
impl Add for Complex {
    type Output = Complex;

    fn add(self, z: Complex) -> Complex {
        Complex::new(self.re + z.re, self.im + z.im)
    }
}

// z1 - z2
impl Sub for Complex {
    type Output = Complex;

    fn sub(self, z: Complex) -> Complex {
        Complex::new(self.re - z.re, self.im - z.im)
    }
}

// z1 * z2
impl Mul for Complex {
    type Output = Complex;

    fn mul(self, z: Complex) -> Complex {
        Complex::new(
            self.re * z.re - self.im * z.im,
            self.re * z.im + self.im * z.re,
        )
    }
}

// z1 / z2
impl Div for Complex {
    type Output = Complex;

    fn div(self, z: Complex) -> Complex {
        let denominator = z.re * z.re + z.im * z.im;
        assert!(denominator != 0.0, "Dzielenie przez 0");

        let re = (self.re * z.re + self.im * z.im) / denominator;
        let im = (self.im * z.re - self.re * z.im) / denominator;

        Complex::new(re, im)
    }
}