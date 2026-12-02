fn is_valid_ip(ip: &str) -> bool {
    ip.parse::<std::net::Ipv4Addr>().is_ok()
}

fn main() {
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test1() {
        let input = "0.0.0.0";
        let expected = true;
        assert_eq!(is_valid_ip(input), expected);
    }

    #[test]
    fn test2() {
        let input = "255.255.255.255";
        let expected = true;
        assert_eq!(is_valid_ip(input), expected);
    }

    #[test]
    fn test3() {
        let input = "1.2.3";
        let expected = false;
        assert_eq!(is_valid_ip(input), expected);
    }

    #[test]
    fn test4() {
        let input = "1.2.3.4.5";
        let expected = false;
        assert_eq!(is_valid_ip(input), expected);
    }

    #[test]
    fn test5() {
        let input = "123.45.67.89";
        let expected = true;
        assert_eq!(is_valid_ip(input), expected);
    }
}