fn coin_combo(mut cents: u64) -> [u64; 4] {
    let mut counts = [0; 4];

    for (i, value) in [1, 5, 10, 25].iter().enumerate().rev() {
        counts[i] = cents / value;
        cents %= value;
    }

    counts
}

fn main() {
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_empty() {
        let input = 0;
        let expected = [0, 0, 0, 0];
        assert_eq!(coin_combo(input), expected);
    }

    #[test]
    fn test2() {
        let input = 6;
        let expected = [1, 1, 0, 0];
        assert_eq!(coin_combo(input), expected);
    }

    #[test]
    fn test3() {
        let input = 12;
        let expected = [2, 0, 1, 0];
        assert_eq!(coin_combo(input), expected);
    }

    #[test]
    fn test4() {
        let input = 31;
        let expected = [1, 1, 0, 1];
        assert_eq!(coin_combo(input), expected);
    }

    #[test]
    fn test5() {
        let input = 53;
        let expected = [3, 0, 0, 2];
        assert_eq!(coin_combo(input), expected);
    }
}