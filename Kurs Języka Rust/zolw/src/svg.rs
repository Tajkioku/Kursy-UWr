use crate::turtle::DrawOp;

pub fn save_svg(ops: &[DrawOp], path: &str) -> std::io::Result<()> {
    let mut svg = String::from(
        "<svg xmlns=\"http://www.w3.org/2000/svg\" \
         viewBox=\"-250 -250 500 500\">\n",
    );

    for op in ops {
        match op {
            DrawOp::Line { x1, y1, x2, y2 } => {
                svg.push_str(&format!(
                    "<line x1=\"{x1}\" y1=\"{}\" \
                     x2=\"{x2}\" y2=\"{}\" stroke=\"black\"/>\n",
                    -y1,
                    -y2
                ));
            }

            DrawOp::Text { x, y, text } => {
                svg.push_str(&format!(
                    "<text x=\"{x}\" y=\"{}\">{}</text>\n",
                    -y,
                    escape(text)
                ));
            }
        }
    }

    svg.push_str("</svg>\n");
    std::fs::write(path, svg)
}

fn escape(text: &str) -> String {
    text.replace('&', "&amp;")
        .replace('<', "&lt;")
        .replace('>', "&gt;")
        .replace('"', "&quot;")
        .replace('\'', "&apos;")
}