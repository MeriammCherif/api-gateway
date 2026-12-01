package esprit.canditature.dto;

/** JSON recu de CANDIDAT (les noms doivent etre identiques aux cles JSON). */
public record Address(Long id, String street, String houseNumber, String zipCode, Long candidateId) {
}
