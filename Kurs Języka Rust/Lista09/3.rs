pub fn count_duplicates(text: &str) -> u32 {
    // ASCII.
    let mut occurrences = [0u8; 256];
    let mut duplicates = 0;

    for byte in text.bytes() {
        let count = &mut occurrences[byte.to_ascii_lowercase() as usize];

        if *count < 2 {
            *count += 1;
            if *count == 2 {
                duplicates += 1;
            }
        }
    }

    duplicates
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_empty() {
        assert_eq!(count_duplicates(""), 0);
    }

    #[test]
    fn test_2() {
        assert_eq!(count_duplicates("abc123"), 0);
    }

    #[test]
    fn test_3() {
        assert_eq!(count_duplicates("aAbBccD"), 3);
    }

    #[test]
    fn test_4() {
        assert_eq!(count_duplicates("1122x3"), 2);
    }

    #[test]
    fn test_5() {
        assert_eq!(count_duplicates("aaaa"), 1);
    }
}
