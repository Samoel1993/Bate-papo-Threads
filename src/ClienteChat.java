import java.io.*;
import java.net.*;

public class ClienteChat {


    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 12345);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Conectado ao servidor...");
            String nomeCliente = in.readLine();
            System.out.println(nomeCliente);

            Thread lerMensagens = new Thread(() -> {
                try {
                    String mensagem;
                    while ((mensagem = in.readLine()) != null) {
                        System.out.println(mensagem);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            lerMensagens.start();

            String mensagem;
            while (true) {
                mensagem = teclado.readLine();
                if (mensagem.equals("sair")) {
                    break;
                }
                out.println(mensagem);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
