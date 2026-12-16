// pub fn part_list(arr: Vec<&str>) -> Vec<(String, String)> {
//     let mut parts = Vec::with_capacity(arr.len().saturating_sub(1));

//     for cut in 1..arr.len() {
//         let (left, right) = arr.split_at(cut); // Lewy przedzial zawiera cut
//         parts.push((left.join(" "), right.join(" "))); // lacze kilka stingow w jeden
//     }

//     parts
// }

pub fn part_list(arr: Vec<&str>) -> String {
    let mut result = String::new();

    for cut in 1..arr.len() {
        let (left, right) = arr.split_at(cut); // Lewy przedzial zawiera cut
        result.push_str(&format!("({}, {})", left.join(" "), right.join(" "))); // lacze kilka stingow w jeden
    }

    result
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_empty() {
        assert!(part_list(vec![]).is_empty());
        assert!(part_list(vec!["sam"]).is_empty());
    }

    #[test]
    fn test_2() {
        assert_eq!(part_list(vec!["kot", "pies"]), "(kot, pies)");
    }

    #[test]
    fn test_3() {
        assert_eq!(part_list(vec!["a", "b", "c"]), "(a, b c)(a b, c)");
    }

    #[test]
    fn test_4() {
        assert_eq!(
            part_list(vec!["a", "b", "c", "d"]),
            "(a, b c d)(a b, c d)(a b c, d)"
        );
    }

    #[test]
    fn test_5() {
        assert_eq!(
            part_list(vec!["raz", "raz", "dwa"]),
            "(raz, raz dwa)(raz raz, dwa)"
        );
    }
}
