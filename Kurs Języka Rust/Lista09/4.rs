pub fn likes(names: &[&str]) -> String {
    match names {
        [] => "no one likes this".to_string(),
        [a] => format!("{a} likes this"),
        [a, b] => format!("{a} and {b} like this"),
        [a, b, c] => format!("{a}, {b} and {c} like this"),
        [a, b, rest @ ..] => format!("{a}, {b} and {} others like this", rest.len()),
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn no_people() {
        assert_eq!(likes(&[]), "no one likes this");
    }

    #[test]
    fn one_person() {
        assert_eq!(likes(&["Ola"]), "Ola likes this");
    }

    #[test]
    fn two_people() {
        assert_eq!(likes(&["Ola", "Jan"]), "Ola and Jan like this");
    }

    #[test]
    fn three_people() {
        assert_eq!(likes(&["Ola", "Jan", "Ewa"]), "Ola, Jan and Ewa like this");
    }

    #[test]
    fn four_people() {
        assert_eq!(
            likes(&["Ola", "Jan", "Ewa", "Marek"]),
            "Ola, Jan and 2 others like this"
        );
    }
}
