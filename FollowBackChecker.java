import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;

public class FollowBackChecker {

    // Method to read a file from ZIP
    public static String readFileFromZip(String zipFilePath, String fileNameInsideZip) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFilePath), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName().equals(fileNameInsideZip)) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        baos.write(buffer, 0, len);
                    }
                    return baos.toString(StandardCharsets.UTF_8);
                }
            }
        }
        throw new FileNotFoundException("File " + fileNameInsideZip + " not found in ZIP");
    }

    // Method to extract Instagram usernames from HTML content
    public static Set<String> extractUsernames(String htmlContent) {
        Pattern pattern = Pattern.compile("https://www\\.instagram\\.com/([a-zA-Z0-9_.]+)");
        Matcher matcher = pattern.matcher(htmlContent);

        Set<String> usernames = new HashSet<>();
        while (matcher.find()) {
            usernames.add(matcher.group(1));
        }
        return usernames;
    }

    public static void main(String[] args) throws IOException {
        String zipFilePath = "C:\\Users\\ADMIN\\Desktop\\Nabila Files\\FollowerChecker\\instagram_data.zip"; // set your ZIP path here
        String followersFile = "connections/followers_and_following/followers_1.html";
        String followingFile = "connections/followers_and_following/following.html";

        // Read HTML files from ZIP
        String followersHtml = readFileFromZip(zipFilePath, followersFile);
        String followingHtml = readFileFromZip(zipFilePath, followingFile);

        // Extract usernames
        Set<String> followers = extractUsernames(followersHtml);
        Set<String> following = extractUsernames(followingHtml);

        // Find people you follow who don't follow back
        Set<String> notFollowingBack = new HashSet<>(following);
        notFollowingBack.removeAll(followers);

        System.out.println("People you follow but who don't follow you back:");
        for (String username : notFollowingBack) {
            System.out.println(username);
        }
    }
}
