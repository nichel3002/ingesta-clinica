package ec.ucacue.ingestaclinica;

public record LecturaDTO(
        String idPaciente,
        String idDispositivo,
        String tipoMedicion,
        double valor,
        String unidad,
        String fechaHora
) {
}
