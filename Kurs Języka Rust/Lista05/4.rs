mod preloaded {
    #[derive(Debug, PartialEq, Eq)]
    pub enum Order {
        Unordered,
        Increasing,
        NotDecreasing,
        Decreasing,
        NotIncreasing,
        Constant,
    }
}

use crate::preloaded::Order;

fn sequence_classifier(arr: &[i32]) -> Order {
    let mut rises = false;
    let mut falls = false;
    let mut ties = false;

    for pair in arr.windows(2) {
        match pair[1].cmp(&pair[0]) {
            std::cmp::Ordering::Greater => rises = true,
            std::cmp::Ordering::Less => falls = true,
            std::cmp::Ordering::Equal => ties = true,
        }
    }

    match (rises, falls, ties) {
        (true, true, _) => Order::Unordered,
        (true, false, false) => Order::Increasing,
        (true, false, true) => Order::NotDecreasing,
        (false, true, false) => Order::Decreasing,
        (false, true, true) => Order::NotIncreasing,
        (false, false, _) => Order::Constant,
    }
}

fn main() {
    let input = [3, 5, 8, 8, 14, 14];
    println!("{:?}", sequence_classifier(&input));
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test1_unordered() {
        let input = [3, 5, 8, 1, 10, 3];
        let expected = Order::Unordered;
        assert_eq!(sequence_classifier(&input), expected);
    }

    #[test]
    fn test2_strictly_monotonic() {
        let input = [3, 5, 8, 9, 10, 14];
        let expected = Order::Increasing;
        assert_eq!(sequence_classifier(&input), expected);

        let input = [14, 9, 8, 5, 3, 1];
        let expected = Order::Decreasing;
        assert_eq!(sequence_classifier(&input), expected);
    }

    #[test]
    fn test3_not_decreasing() {
        let input = [3, 5, 8, 8, 14, 14];
        let expected = Order::NotDecreasing;
        assert_eq!(sequence_classifier(&input), expected);
    }

    #[test]
    fn test4_non_increasing() {
        let input = [14, 14, 8, 8, 5, 3];
        let expected = Order::NotIncreasing;
        assert_eq!(sequence_classifier(&input), expected);
    }

    #[test]
    fn test5_constant() {
        let input = [4, 4, 4, 4, 4, 4];
        let expected = Order::Constant;
        assert_eq!(sequence_classifier(&input), expected);
    }
}
