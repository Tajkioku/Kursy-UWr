pub fn wave(s: &str) -> Vec<String> {
    let mut ans = Vec::new();
    let characters: Vec<char> = s.chars().collect();

    for i in 0..characters.len() {
        if characters[i].is_whitespace() {
            continue;
        }

        let mut wave = characters.clone();
        wave[i] = wave[i].to_ascii_uppercase();
        ans.push(wave.into_iter().collect());
    }

    ans
}

fn main() {
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_1() {
        assert_eq!(
            wave("hello"),
            vec!["Hello", "hEllo", "heLlo", "helLo", "hellO"]
        );
    }

    #[test]
    fn test_2() {
        assert_eq!(
            wave(" a b "),
            vec![" A b ", " a B "]
        );
    }

    #[test]
    fn test_empty() {
        let result: Vec<String> = vec![];
        assert_eq!(wave(""), result);
    }

    #[test]
    fn test_4() {
        let result: Vec<String> = vec![];
        assert_eq!(wave("   "), result);
    }

    #[test]
    fn test_5() {
        assert_eq!(wave("a"), vec!["A"]);
    }
}