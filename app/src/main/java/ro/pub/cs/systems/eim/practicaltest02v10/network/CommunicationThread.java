package ro.pub.cs.systems.eim.practicaltest02v10.network;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URLEncoder;

import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.EntityUtils;
import ro.pub.cs.systems.eim.practicaltest02v10.general.Constants;
import ro.pub.cs.systems.eim.practicaltest02v10.general.Utilities;

public class CommunicationThread extends Thread {

    private final ServerThread serverThread;
    private final Socket socket;

    public CommunicationThread(ServerThread serverThread, Socket socket) {
        this.serverThread = serverThread;
        this.socket = socket;
    }

    @Override
    public void run() {
        if (socket == null) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] Socket is null!");
            return;
        }
        try {
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);

            Log.i(Constants.TAG, "[COMMUNICATION THREAD] Waiting for parameters from client (city / information type!");
            String prefix = bufferedReader.readLine();
            if (prefix == null || prefix.isEmpty()) return;

//            if (city == null || city.isEmpty() || informationType == null || informationType.isEmpty()) {
//                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error receiving parameters from client (city / information type!");
//                return;
//            }


            String result = null;

            // 2. Verificăm Cache (Modifică ServerThread să aibă HashMap<String, String>)
            /* Daca nu ai modificat tipul HashMap in ServerThread, comenteaza liniile cu cache momentan */
            /* if (serverThread.getData().containsKey(prefix)) {
                 result = serverThread.getData().get(prefix);
            }
            */

            if (result == null) {
                // 3. HTTP Request (Folosind librăria ta Apache care merge)
                HttpClient httpClient = new DefaultHttpClient();
                String encodedPrefix = URLEncoder.encode(prefix, "UTF-8");
                // ATENTIE: Asigura-te ca in Constants ai URL-ul de Google
                HttpGet httpGet = new HttpGet(Constants.WEB_SERVICE_ADDRESS + encodedPrefix);

                String pageSourceCode = EntityUtils.toString(httpClient.execute(httpGet).getEntity());

                // 4. PARSAREA JSON (AICI CRAPA INAINTE)
                // Google intoarce: ["cafea", ["cafea 1", "cafea 2"], ...]
                // Deci folosim JSONArray, nu JSONObject
                JSONArray responseArray = new JSONArray(pageSourceCode);

                // Sugestiile sunt la indexul 1
                JSONArray suggestions = responseArray.getJSONArray(1);

                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < suggestions.length(); i++) {
                    sb.append(suggestions.getString(i));
                    if (i < suggestions.length() - 1) sb.append(", ");
                }
                result = sb.toString();

                // serverThread.setData(prefix, result);
            }

            printWriter.println(result);
            printWriter.flush();
//            if (result == null) {
//                // 3. HTTP Request (Folosind librăria ta Apache care merge)
//                HttpClient httpClient = new DefaultHttpClient();
//                String encodedPrefix = URLEncoder.encode(prefix, "UTF-8");
//
//                HttpGet httpGet = new HttpGet(Constants.WEB_SERVICE_ADDRESS + encodedPrefix);
//                String pageSourceCode = EntityUtils.toString(httpClient.execute(httpGet).getEntity());
//
//                JSONArray responseArray = new JSONArray(pageSourceCode);
//                JSONArray suggestions = responseArray.getJSONArray(1);
//
//                StringBuilder sb = new StringBuilder();
//                for (int i = 0; i < suggestions.length(); i++) {
//                    sb.append(suggestions.getString(i)).append("\n");
//                }
//
//                result = sb.toString().trim();
//
//                printWriter.println(result);
//                printWriter.flush();
//
//            }
        } catch (IOException | JSONException ioException) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ioException) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
            }
        }
    }

}
