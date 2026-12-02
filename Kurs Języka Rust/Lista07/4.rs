pub fn encode(message: String, key: u32) -> Vec<u32> {
    let key_digits: Vec<u32> = key
        .to_string()
        .bytes()
        .map(|digit| (digit - b'0') as u32)
        .collect();

    message
        .bytes()
        .enumerate()
        .map(|(index, letter)| {
            (letter - b'a' + 1) as u32
                + key_digits[index % key_digits.len()]
        })
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_1() {
        assert_eq!(
            encode("scout".to_string(), 1939),
            vec![20, 12, 18, 30, 21]
        );
    }

    #[test]
    fn test_2() {
        assert_eq!(
            encode("masterpiece".to_string(), 1939),
            vec![14, 10, 22, 29, 6, 27, 19, 18, 6, 12, 8]
        );
    }

    #[test]
    fn test_one_letter() {
        assert_eq!(encode("a".to_string(), 1939), vec![2]);
    }

    #[test]
    fn test_reapet_key() {
        assert_eq!(encode("abc".to_string(), 12), vec![2, 4, 4]);
    }

    #[test]
    fn test_empty() {
        assert_eq!(encode("".to_string(), 1939), Vec::<u32>::new());
    }
}