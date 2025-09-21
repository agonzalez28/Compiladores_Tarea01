package Analizador_Lexico;

import java.io.*;
import java.util.*;
import java.util.regex.*;

/* Implementar un Analizador Léxico que reconozca números, literales en cadena y signos de puntuación */
public class AnalizadorLexico {

    private static final LinkedHashMap<Pattern, String> tokens = new LinkedHashMap<>();

    /* Se define los tokens validos */
    static {
        tokens.put(Pattern.compile("^\\{"), "L_LLAVE");
        tokens.put(Pattern.compile("^\\}"), "R_LLAVE");
        tokens.put(Pattern.compile("^\\["), "L_CORCHETE");
        tokens.put(Pattern.compile("^\\]"), "R_CORCHETE");
        tokens.put(Pattern.compile("^:"), "DOS_PUNTOS");
        tokens.put(Pattern.compile("^,"), "COMA");
        tokens.put(Pattern.compile("^\"(.*?)\""), "STRING");
        tokens.put(Pattern.compile("^[0-9]+(\\.[0-9]+)?([eE][+-]?[0-9]+)?"), "NUMBER");
        tokens.put(Pattern.compile("^(true|TRUE)"), "PR_TRUE");
        tokens.put(Pattern.compile("^(false|FALSE)"), "PR_FALSE");
        tokens.put(Pattern.compile("^(null|NULL)"), "PR_NULL");
    }

    public static void main(String[] args) {
        /* Archivos de entrada y salida */
        String inputFile = "fuente.txt";
        String outputFile = "output.txt";

        try (
            BufferedReader br = new BufferedReader(new FileReader(inputFile));
            BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))
        ) {
            /* Lectura del archivo en formato JSON */
            StringBuilder json = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                json.append(line.trim()).append(" ");
            }

            String contenido = json.toString().trim();
            int indent = 0;
            /* Se analiza linea por linea el contenido del archivo fuente */
            while (!contenido.isEmpty()) {
                contenido = contenido.stripLeading();
                boolean matched = false;

                for (Map.Entry<Pattern, String> entry : tokens.entrySet()) {
                    Matcher matcher = entry.getKey().matcher(contenido);
                    if (matcher.find()) {
                        String lexema = matcher.group();
                        String token = entry.getValue();

                        if (token.equals("R_LLAVE") || token.equals("R_CORCHETE")) {
                            indent--;
                        }

                        bw.write("\t".repeat(indent) + token);
                        bw.newLine();

                        if (token.equals("L_LLAVE") || token.equals("L_CORCHETE")) {
                            indent++;
                        }

                        contenido = contenido.substring(lexema.length());
                        matched = true;
                        break;
                    }
                }

                if (!matched) {
                    int pos = contenido.indexOf(" ");
                    String error = (pos == -1) ? contenido : contenido.substring(0, pos);
                    System.err.println("Error lexico: '" + error + "'");
                    break;
                }
            }

            // Imprimir EOF al final
            bw.write("EOF");
            bw.newLine();

            System.out.println("Finalizado correctamente ...");

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}

