package dev.azurite.spigot.configs.extra;

import dev.azurite.spigot.utils.JavaUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ConfigCommenter {

    private final Map<String, String> comments = new HashMap<>();
    private final Map<String, String> commentsNextTo = new HashMap<>();
    private String header = null;

    public void addCommentNextTo(String path, String comment) {
        commentsNextTo.put(path, comment);
    }

    /**
     * Add comment to a config option.<br>
     * Supports multiline comments!
     *
     * @param path    Config path to add comment to
     * @param comment Comment to add
     */
    public void addComment(String path, String comment) {
        comments.put(path, comment);
    }

    /**
     * Set the header for this config file
     *
     * @param header Header to add
     */
    public void setHeader(String header) {
        this.header = header;
    }

    /**
     * Saves comments to config file
     *
     * @param file File to save to
     * @throws IOException io
     */
    public void saveComments(File file) throws IOException {
        ArrayList<String> lines = (ArrayList<String>) Files.readAllLines(file.toPath());
        lines.removeIf(s -> s.trim().startsWith("#") || s.trim().length() <= 4);
        if (header != null && !header.isEmpty()) lines.add(0, "# " + header.replace("\n", "\n# ") + "\n");

        for (Map.Entry<String, String> comment : comments.entrySet()) {
            int line = JavaUtils.findKey(lines, comment.getKey());

            if (line == -1) {
                throw new IllegalStateException(String.format("You are trying to add a comment to key \"%s\" which does not exist!", comment.getKey()));
            }

            if (line >= 0) {
                String prefix = JavaUtils.repeat(" ", JavaUtils.getIndentation(lines.get(line))) + "# ";
                boolean noNewline = JavaUtils.getIndentation(lines.get(line)) > JavaUtils.getIndentation(lines.get(line - 1));
                lines.add(line, (noNewline ? "" : "\n") + prefix + comment.getValue().replace("\n", "\n" + prefix));
            } else {
                System.out.printf("Failed to find key %s in %s!", comment.getKey(), file);
            }
        }

        for (Map.Entry<String, String> comment : commentsNextTo.entrySet()) {
            int line = JavaUtils.findKey(lines, comment.getKey());

            if (line == -1) {
                throw new IllegalStateException(String.format("You are trying to add a comment to key \"%s\" which does not exist!", comment.getKey()));
            }

            if (line >= 0) {
                lines.set(line, lines.get(line) + " # " + comment.getValue());
            } else {
                System.out.printf("Failed to find key %s in %s!", comment.getKey(), file);
            }
        }

        String text = String.join("\n", lines);
        FileWriter fw = new FileWriter(file);
        fw.write(text);
        fw.close();
    }
}