fn sequences(n: i32) -> (Vec<i32>, Vec<i32>) {
    if n <= 0 {
        return (Vec::new(), Vec::new());
    }

    let mut john = Vec::with_capacity(n as usize);
    let mut ann = Vec::with_capacity(n as usize);
    john.push(0);
    ann.push(1);

    for day in 1..n {
        let previous = (day - 1) as usize;

        // W dniu 1 Ann potrzebuje wyniku Johna z tego samego dnia.
        let john_today = day - ann[john[previous] as usize];
        john.push(john_today);

        let ann_today = day - john[ann[previous] as usize];
        ann.push(ann_today);
    }

    (john, ann)
}

pub fn john(n: i32) -> Vec<i32> {
    sequences(n).0
}

pub fn ann(n: i32) -> Vec<i32> {
    sequences(n).1
}

pub fn sum_john(n: i32) -> i32 {
    john(n).into_iter().sum()
}

pub fn sum_ann(n: i32) -> i32 {
    ann(n).into_iter().sum()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_empty() {
        assert!(john(0).is_empty());
        assert!(ann(0).is_empty());
        assert_eq!(sum_john(0), 0);
        assert_eq!(sum_ann(0), 0);
    }

    #[test]
    fn test_first_day() {
        assert_eq!(john(1), vec![0]);
        assert_eq!(ann(1), vec![1]);
    }

    #[test]
    fn test_john() {
        assert_eq!(john(11), vec![0, 0, 1, 2, 2, 3, 4, 4, 5, 6, 6]);
    }

    #[test]
    fn test_ann() {
        assert_eq!(ann(6), vec![1, 1, 2, 2, 3, 3]);
    }

    #[test]
    fn test_big() {
        assert_eq!(sum_john(75), 1720);
        assert_eq!(sum_ann(150), 6930);
    }
}
