pub fn bouncing_ball(h: f64, bounce: f64, window: f64) -> i32 {
    if h <= 0.0 || bounce <= 0.0 || bounce >= 1.0 || window >= h {
        return -1;
    }

    let heights_above_window = std::iter::successors(Some(h), |height| {
        Some(height * bounce)
    })
    .take_while(|height| *height > window)
    .count();

    (2 * heights_above_window - 1) as i32
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test1() {
        assert_eq!(bouncing_ball(3.0, 0.66, 1.5), 3);
    }

    #[test]
    fn test2() {
        assert_eq!(bouncing_ball(30.0, 0.66, 1.5), 15);
    }

    #[test]
    fn test3() {
        assert_eq!(bouncing_ball(30.0, 0.75, 1.5), 21);
    }

    #[test]
    fn test4() {
        assert_eq!(bouncing_ball(3.0, 1.0, 1.5), -1);
    }

    #[test]
    fn test5() {
        assert_eq!(bouncing_ball(0.0, 0.5, 3.0), -1);
    }
}