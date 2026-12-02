mod complex;
pub use complex::Complex;

use std::fs::File;
use std::io::{Result, Write};

pub struct Image {
    pub width: usize,
    pub height: usize,
    pixels: Vec<u8>,
}

impl Image {
    /// Tworzy pusty obraz
    pub fn new(width: usize, height: usize) -> Self {
        let size = 3 * width * height;
        Image {
            width,
            height,
            pixels: vec![0; size],
        }
    }

    fn index(&self, x: usize, y: usize) -> usize {
        (y * self.width + x) * 3
    }

    /// Ustawia kolor piksela
    pub fn set_pixel(&mut self, x: usize, y: usize, r: u8, g: u8, b: u8) {
        if x >= self.width || y >= self.height {
            return;
        }
        let i = self.index(x, y);
        self.pixels[i] = r;
        self.pixels[i + 1] = g;
        self.pixels[i + 2] = b;
    }

    /// Zwraca kolor piksela (r, g, b).
    pub fn get_pixel(&self, x: usize, y: usize) -> (u8, u8, u8) {
        if x >= self.width || y >= self.height {
            return (0, 0, 0);
        }
        let i = self.index(x, y);
        (
            self.pixels[i],
            self.pixels[i + 1],
            self.pixels[i + 2],
        )
    }

    /// Zapis do PPM
    pub fn save_ppm(&self, filename: &str) -> Result<()> {
        let mut file = File::create(filename)?;

        writeln!(file, "P3")?;
        writeln!(file, "{} {}", self.width, self.height)?;
        writeln!(file, "255")?;

        for y in 0..self.height {
            for x in 0..self.width {
                let i = self.index(x, y);
                let r = self.pixels[i];
                let g = self.pixels[i + 1];
                let b = self.pixels[i + 2];
                writeln!(file, "{} {} {}", r, g, b)?;
            }
        }

        Ok(())
    }
}

/// Rysuje Mandelbrota wokol srodka
pub fn render_mandelbrot(image: &mut Image, center: Complex, scale: f64, max_iterations: u32) {
    for y in 0..image.height {
        for x in 0..image.width {
            let re = center.re + (x as f64 - image.width as f64 / 2.0) * scale;
            let im = center.im + (image.height as f64 / 2.0 - y as f64) * scale;
            let c = Complex::new(re, im);
            let mut z = Complex::new(0.0, 0.0);
            let mut iterations = 0;

            while z.abs2() <= 4.0 && iterations < max_iterations {
                z = z * z + c;
                iterations += 1;
            }

            let mut color = 0;
            if iterations < max_iterations {
                color = iterations.min(255) as u8;
            }
            image.set_pixel(x, y, color, color, color);
        }
    }
}

