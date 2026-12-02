fn capitalize(s: &str) -> Vec<String> {
    let mut even = String::with_capacity(s.len());
    let mut odd = String::with_capacity(s.len());

    for (i, ch) in s.chars().enumerate() {
        if i % 2 == 0 {
            even.push(ch.to_ascii_uppercase());
            odd.push(ch);
        } else {
            even.push(ch);
            odd.push(ch.to_ascii_uppercase());
        }
    }

    vec![even, odd]
}

fn main() {
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test1() {
        let input = "abcdef";
        let expected = ["AbCdEf", "aBcDeF"];
        assert_eq!(capitalize(input), expected);
    }

    #[test]
    fn test2() {
        let input = "";
        let expected = ["", ""];
        assert_eq!(capitalize(input), expected);
    }

    #[test]
    fn test3() {
        let input = "abc";
        let expected = ["AbC", "aBc"];
        assert_eq!(capitalize(input), expected);
    }

    #[test]
    fn test4() {
        let input = "ab";
        let expected = ["Ab", "aB"];
        assert_eq!(capitalize(input), expected);
    }

    #[test]
    fn test5() {
        let input = "a";
        let expected = ["A", "a"];
        assert_eq!(capitalize(input), expected);
    }
}