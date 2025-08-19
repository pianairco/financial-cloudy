package ir.piana.cloud.financial.common.tools.bcrypthash;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Stream;

@SpringBootApplication
public class BCryptHashApplication {

    public static void main(String[] args) throws ClassNotFoundException {
        SpringApplication.run(BCryptHashApplication.class, args);
    }

    private static PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Bean
    CommandLineRunner commandLineRunner(
            ApplicationContext context) {

        return args -> {
            if (processInput(context, args)) {
                exit(context);
                return;
            }

            Scanner scanner = new Scanner(System.in);
            boolean lastProcessed = true;
            while (true) {
                String read = read(scanner, lastProcessed);
                if (read.equals("exit")) {
                    break;
                }
                lastProcessed = process(read);
            }
            exit(context);
        };
    }

    String read(Scanner scanner, boolean lastProcessed) {
        if (lastProcessed) {
            System.out.printf("""
                    ******************************
                    
                    Enter password command (i.e. enc ${raw} | match ${raw} ${encrypted} | exit):""");
        } else {
            System.out.printf("""
                    ******************************
                    
                    Your last command was incorrect
                    Enter password command (i.e. enc ${raw} | match ${raw} ${encrypted} | exit):""");
        }

        return scanner.nextLine();
    }

    boolean processInput(ApplicationContext context, String[] commandParts) {
        if (commandParts == null || commandParts.length == 0) {
            return false;
        }
        else if (commandParts.length > 3) {
            System.out.println("Invalid command line arguments! Going to console");
            return false;
        }
        else if (commandParts.length == 1 && commandParts[0].equals("exit")) {
            System.out.println("command line arguments force to exit");
            exit(context);
            return true;
        } else if (commandParts.length == 2 && commandParts[0].equals("enc")) {
            System.out.println("""
            *********************************
            with arguments command 'enc'""");
            process(String.join(" ", commandParts));
            return true;
        } else if (commandParts.length == 3 && commandParts[0].equals("match")) {
            System.out.println("""
                    *********************************
                    with arguments command 'match'""");
            process(String.join(" ", commandParts));
            return true;
        }
        return false;
    }

    boolean process(String command) {
        if (!command.contains(" ")) {
            return false;
        }
        if (command.startsWith("enc") && command.contains(" ")) {
            String raw = command.split(" ")[1].trim();
            String encoded = encoder.encode(raw);
            System.out.printf("""
                        *******************************
                        
                        encoded is %s
                        
                        *******************************
                        """, encoded);
            return true;
        }
        if (command.startsWith("match") && command.contains(" ")) {
            String[] commandParts = command.split(" ");
            if (commandParts.length < 3) {
                return false;
            }
            boolean matches = encoder.matches(commandParts[1], commandParts[2]);
            System.out.printf("""
                    *******************************
                    
                    match is %s
                    
                    *******************************
                    """, matches ? "successful" : "failed");
            return true;
        }
        return false;
    }

    void exit(ApplicationContext context) {
        int exitCode = SpringApplication.exit(context, () -> 0); // 0 = success
        System.exit(exitCode);
    }
}
