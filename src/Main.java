import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class GUIChat extends Application {
    private static int PORT = 1571;
    private static String LOCALHOST = "localhost";
    private volatile ConnectionHandler connection;
    private Button connectButton,listenButton,closeButton,sendBtn;
    private TextArea transcript;
    private TextField inputMsg;
    private enum ConnectionState {CONNECTING,CONNECTED,CLOSED,LISTENING}
    private Stage window;


    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        connectButton = new Button("Connect");
        connectButton.setOnAction(this::doAction);
        listenButton = new Button("Listen");
        listenButton.setOnAction(this::doAction);
        sendBtn = new Button("Send");
        sendBtn.setOnAction(this::doAction);
        sendBtn.setDisable(true);
        transcript = new TextArea();
        transcript.setEditable(false);
        inputMsg = new TextField();
        inputMsg.setEditable(false);
        closeButton = new Button("Close Connection");
        closeButton.setOnAction(this::doAction);
        closeButton.setDisable(true);
        HBox box1 = new HBox(5,connectButton,listenButton,closeButton);
        box1.setAlignment(Pos.CENTER);
        HBox box2 = new HBox(5,inputMsg,sendBtn);
        HBox.setHgrow(inputMsg, Priority.ALWAYS);
        box2.setAlignment(Pos.CENTER);
        HBox box3 = new HBox(5,transcript);
        HBox.setHgrow(transcript, Priority.ALWAYS);
        VBox box = new VBox(5,box3,box2,box1);
        BorderPane root = new BorderPane(box);
        root.setCenter(box);
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle("GUIChat");
        primaryStage.show();



    }
    private void doAction(ActionEvent event){
        Object butt = event.getSource();
        if (butt == connectButton){
           connection = new ConnectionHandler(LOCALHOST,PORT);
           listenButton.setDisable(true);
           closeButton.setDisable(false);
        } else if (butt == listenButton){
            connection = new ConnectionHandler(PORT);
            connectButton.setDisable(true);
            closeButton.setDisable(false);
        } else if (butt == sendBtn){
            if (inputMsg!=null){
            connection.send(inputMsg.getText());
            inputMsg.clear();}
        } else if (butt==closeButton) {
            connection.close();

        }
    }



    public class ConnectionHandler extends Thread{
        String localhost;
        volatile ConnectionState state;
        Socket socket;
        ServerSocket listening;
        BufferedReader in;
        PrintWriter out;
        int port;

        ConnectionHandler(int port){
            this.port = port;
            state = ConnectionState.LISTENING;
            try {
                setDaemon(true);
            } catch (Exception e) {
            } appendTxt("Waiting for connection");
            start();

        }
        ConnectionHandler(String localhost, int port){
            this.port = port;
            this.localhost = localhost;
            state = ConnectionState.CONNECTING;
            try {
                setDaemon(true);
            } catch (Exception e) {
            } start();
            appendTxt("Trying to establish a connection");
        } synchronized  void connectionOpened() throws IOException {

            listening = null;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(),true);
            Platform.runLater(()-> {
                sendBtn.setDisable(false);
                connectButton.setDisable(true); listenButton.setDisable(true);closeButton.setDisable(false);
                inputMsg.setEditable(true);
            });  appendTxt("Connection established");
            state = ConnectionState.CONNECTED;
        }

        //append text
        synchronized void appendTxt(String msg){
            Platform.runLater(()->transcript.appendText(msg + "\n"));
        } //send message
        synchronized void send(String msg){
            if (state==ConnectionState.CONNECTED){
                try {
                    out.println(msg);
                } catch (Exception e) {

                }
            appendTxt("Me " + msg);}

        }
        synchronized void recieved(String msg){
            if (state==ConnectionState.CONNECTED)
                appendTxt("recieved: " + msg);
        }
        synchronized void cleanup(){
            state = ConnectionState.CLOSED;
            Platform.runLater( ()-> { sendBtn.setDisable(true);
                    closeButton.setDisable(false); connectButton.setDisable(false);listenButton.setDisable(false);
                    inputMsg.setEditable(false);});
            if (socket!=null && !socket.isClosed()){
                try {
                    socket.close();
                } catch (IOException e) {
                }
            }
                    listening = null;socket = null; in=null; out = null;
        }
        synchronized void connectionClosedfromOtherSide(){
            if (state==ConnectionState.CONNECTED){
                appendTxt("Connection closed from other side");
                state= ConnectionState.CLOSED;
            }}
        synchronized void close(){
            if (state==ConnectionState.CONNECTED||state==ConnectionState.CONNECTING||state==ConnectionState.LISTENING){
               try { if (listening!=null){listening.close();}
                  if (socket!=null){ socket.close();}
                   connectButton.setDisable(false);
                   listenButton.setDisable(false);
               } catch (IOException e) {

               }

            }
        }
      public   void run(){
            try {


            if (state==ConnectionState.CONNECTING){
                socket = new Socket(localhost,port);}
            else if (state==ConnectionState.LISTENING){
                listening = new ServerSocket(port);
                socket = listening.accept();
                listening.close();
            }
            connectionOpened();
            while (state==ConnectionState.CONNECTED){
                String message;
                message = in.readLine();
                if(message==null){
                    connectionClosedfromOtherSide();
                } else
                    recieved(message);
            }

            } catch (Exception e) {
                appendTxt("Error" + e);
            }
            finally {
                cleanup();
            }

        }

    }
}
