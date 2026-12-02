use std::env;
use std::process;

use fraktal::{render_mandelbrot, Complex, Image};

fn print_help() {
    eprintln!(
        "Uzycie:
  cargo run --release -- [szer] [wys] [plik.ppm] [opcje]

Opcje:
  --center RE IM     (domyslnie -0.75 0.0)
  --scale S          jednostki na piksel w osi X (domyslnie 0.003)
  --max-iter N       maks. iteracje (domyslnie 500)

Przyklady:
  cargo run --release -- 1200 800 mandelbrot.ppm
"
    );
}

fn main() {
    let mut args = env::args().skip(1).collect::<Vec<_>>();
    if args.len() < 3 {
        print_help();
        process::exit(1);
    }

    let width: usize = args[0].parse().expect("szerokosc musi byc liczba");
    let height: usize = args[1].parse().expect("wysokosc musi byc liczba");
    let out = args[2].clone();
    args.drain(0..3);

    // Domyslne parametry
    let mut center = Complex::new(-0.75, 0.0);
    let mut scale = 0.003_f64; // im mniejsze, tym wieksze zblizenie
    let mut max_iter: u32 = 500;

    // Prosty parser flag
    let mut i = 0;
    while i < args.len() {
        match args[i].as_str() {
            "--center" => {
                let re: f64 = args.get(i + 1).expect("brak RE").parse().unwrap();
                let im: f64 = args.get(i + 2).expect("brak IM").parse().unwrap();
                center = Complex::new(re, im);
                i += 3;
            }
            "--scale" => {
                scale = args.get(i + 1).expect("brak S").parse().unwrap();
                i += 2;
            }
            "--max-iter" => {
                max_iter = args.get(i + 1).expect("brak N").parse().unwrap();
                i += 2;
            }
            "--help" | "-h" => {
                print_help();
                return;
            }
            other => {
                eprintln!("Nieznana opcja: {other}");
                print_help();
                process::exit(1);
            }
        }
    }

    let mut img = Image::new(width, height);
    render_mandelbrot(&mut img, center, scale, max_iter);

    if out.to_lowercase().ends_with(".ppm") {
        img.save_ppm(&out).expect("Nie udalo sie zapisac PPM");

    } else {
        eprintln!("Nieznane rozszerzenie pliku wyjsciowego (uzyj .ppm)");
        process::exit(1);
    }

    println!("Zapisano: {}", out);
}