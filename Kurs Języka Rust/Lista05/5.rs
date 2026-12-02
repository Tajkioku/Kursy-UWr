fn xo(s: &str) -> bool {
    let mut xs = 0usize;
    let mut os = 0usize;

    for ch in s.chars() {
        match ch {
            'x' | 'X' => xs += 1,
            'o' | 'O' => os += 1,
            _ => {}
        }
    }

    xs == os
}

fn main() {
    println!("{}", xo("ooxXm"));
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_empty() {
        let input = "";
        let expected = true;
        assert_eq!(xo(input), expected);
    }

    #[test]
    fn test2() {
        let input = "xooxx";
        let expected = false;
        assert_eq!(xo(input), expected);
    }

    #[test]
    fn test3() {
        let input = "ooxX";
        let expected = true;
        assert_eq!(xo(input), expected);
    }

    #[test]
    fn test4() {
        let input = "abcabcabc";
        let expected = true;
        assert_eq!(xo(input), expected);
    }

    #[test]
    fn test5() {
        let input = "aaoo";
        let expected = false;
        assert_eq!(xo(input), expected);
    }
}
