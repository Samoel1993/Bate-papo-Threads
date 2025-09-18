import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servidor {

    private static Set<PrintWriter> clientes = new HashSet<>();
    private static ExecutorService pool = Executors.newCachedThreadPool();


    public static void main(String[] args) {
        System.out.println("Servidor iniciando..........");

        try(ServerSocket servidorSocket = new ServerSocket(12345)){
            while (true){
                Socket socketCliente = servidorSocket.accept();
                System.out.println("Cliente conectado: " + socketCliente.getInetAddress().getHostAddress());
                pool.execute(new ClienteHandler(socketCliente));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static class ClienteHandler implements Runnable{
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String nomeCliente;


        public ClienteHandler(Socket socket){
            this.socket = socket;
        }


        @Override
        public void run() {
            try{
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Digite seu nome: ");
                nomeCliente = in.readLine();
                synchronized (clientes){
                    clientes.add(out);
                }

                broadcast(nomeCliente + " entrou no chat");

                String mensagem;
                while ((mensagem = in.readLine()) != null){
                    if(mensagem.equals(",")){
                        break;
                    }
                    broadcast(nomeCliente + ": " + mensagem);
                }
            }catch (IOException e){
                e.printStackTrace();
            }finally {
                try {
                    socket.close();
                    synchronized (clientes){
                        clientes.remove(out);
                    }
                    broadcast(nomeCliente + " saiu do chat");

                }catch (IOException e){
                    e.printStackTrace();
                }
            }

        }

        private void broadcast(String mensagem){
            synchronized (clientes){
                for (PrintWriter cliente :  clientes){
                    cliente.println(mensagem);
                }
            }
        }
    }

}
