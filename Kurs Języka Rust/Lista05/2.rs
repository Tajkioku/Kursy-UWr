fn index_equals_value(nums: &[i32]) -> i32 {
    match nums.iter() // &x
    .enumerate()
    .find(|(i, x)| **x == *i as i32) { // &(i, &x)
        Some((_, x)) => *x,
        None => -1,
    }
}

fn main() {
    // let input1 = [-8, 0, 2, 5];
    // let output1 = 2;

    // let input2 = [-1, 0, 3, 6];
    // let output2 = -1;
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_empty() {
        let array = vec![];
        let expected = -1;
        assert_eq!(index_equals_value(&array), expected);
    }

    #[test]
    fn test2() {
        let array = vec![0, 2, 3, 4, 5];
        let expected = 0;
        assert_eq!(index_equals_value(&array), expected);
    }

    #[test]
    fn test3() {
        let array = vec![2, 2, 1, 1, 4];
        let expected = 4;
        assert_eq!(index_equals_value(&array), expected);
    }

    #[test]
    fn test4() {
        let array = vec![-8, 0, 2, 5];
        let expected = 2;
        assert_eq!(index_equals_value(&array), expected);
    }

    #[test]
    fn test5() {
        let array = vec![-1, 0, 3, 6];
        let expected = -1;
        assert_eq!(index_equals_value(&array), expected);
    }
}
