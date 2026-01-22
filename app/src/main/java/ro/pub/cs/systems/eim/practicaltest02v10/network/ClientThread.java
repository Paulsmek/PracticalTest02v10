package ro.pub.cs.systems.eim.practicaltest02v10.network;

import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

import ro.pub.cs.systems.eim.practicaltest02v10.general.Constants;
import ro.pub.cs.systems.eim.practicaltest02v10.general.Utilities;

public class ClientThread extends Thread {

    private final String address;
    private final int port;
    private final String prefix;
    private final String informationType;
    private final TextView weatherForecastTextView;

    private Socket socket;

    public ClientThread(String address, int port, String prefix, String informationType, TextView weatherForecastTextView) {
        this.address = address;
        this.port = port;
        this.prefix = prefix;
        this.informationType = informationType;
        this.weatherForecastTextView = weatherForecastTextView;
    }

    @Override
    public void run() {
        try {
            socket = new Socket(address, port);
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);
            printWriter.println(prefix);
            printWriter.flush();
            printWriter.flush();
            String information;
            while ((information = bufferedReader.readLine()) != null) {
                final String result = information;

                // UI Thread update
                weatherForecastTextView.post(new Runnable() {
                    @Override
                    public void run() {
                        // Cerința cere Toast:
                        Toast.makeText(weatherForecastTextView.getContext(), result, Toast.LENGTH_LONG).show();

                        // Opțional lasă și setText ca să vezi și pe ecran:
                        weatherForecastTextView.setText(result);
                    }
                });
            }
        } catch (IOException ioException) {
            Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException ioException) {
                    Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
                }
            }
        }
    }

}
