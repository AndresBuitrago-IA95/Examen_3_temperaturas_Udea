package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import modelos.Temperatura;

public class TemperaturaServicio {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("d/M/yyyy");

    public static List<Temperatura> getDatos(String nombreArchivo) {
        try (java.util.stream.Stream<String> lineas = Files.lines(Paths.get(nombreArchivo))) {
            return lineas.skip(1)

                    .filter(linea -> !linea.trim().isEmpty())
                    .map(linea -> linea.split(","))
                    .map(textos -> new Temperatura(
                            textos[0],
                            LocalDate.parse(textos[1], FORMATO_FECHA),
                            Double.parseDouble(textos[2])))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("Error al cargar datos desde: " + nombreArchivo);
            e.printStackTrace();
            return Collections.emptyList();
        }
    }


    public static List<String> getCiudades(List<Temperatura> datos) {
        return datos.stream()
                .map(Temperatura::getCiudad)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public static Map<String, Double> getPromediosPorCiudad(List<Temperatura> datos, LocalDate desde, LocalDate hasta) {
        return datos.stream()
                .filter(t -> !t.getFecha().isBefore(desde) && !t.getFecha().isAfter(hasta))
                .collect(Collectors.groupingBy(
                        Temperatura::getCiudad,
                        Collectors.averagingDouble(Temperatura::getValor)));
    }

    public static Optional<Temperatura> getMasCalurosa(List<Temperatura> datos, LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .max((t1, t2) -> Double.compare(t1.getValor(), t2.getValor()));
    }

    public static Optional<Temperatura> getMenosCalurosa(List<Temperatura> datos, LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .min((t1, t2) -> Double.compare(t1.getValor(), t2.getValor()));
    }
}
