package com.yychat.control;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class KimiClient {
    public static String chat(String prompt){
        String apiUrl = System.getenv("https://api.moonshot.cn/v1");
        String apiKey = System.getenv("sk-wpnnQDFbltePa6e7iSgztDCyQBlElRbKu0C6S0ICXf03ScnG33");
        if(apiUrl == null || apiUrl.isEmpty()) return "Kimi未配置URL";
        if(apiKey == null || apiKey.isEmpty()) return "Kimi未配置API KEY";
        try{
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer "+apiKey);
            conn.setDoOutput(true);
            String body = "{\"prompt\":\""+escape(prompt)+"\"}";
            try(OutputStream os = conn.getOutputStream()){
                os.write(body.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            int code = conn.getResponseCode();
            BufferedReader br = new BufferedReader(new InputStreamReader(
                code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream(),
                java.nio.charset.StandardCharsets.UTF_8
            ));
            StringBuilder sb = new StringBuilder();
            String line;
            while((line = br.readLine()) != null){ sb.append(line); }
            br.close();
            String resp = sb.toString();
            return resp == null || resp.isEmpty() ? "Kimi无响应" : resp;
        }catch(Exception e){
            return "Kimi调用失败: "+e.getMessage();
        }
    }
    private static String escape(String s){
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
