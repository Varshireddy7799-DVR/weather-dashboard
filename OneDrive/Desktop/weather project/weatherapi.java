import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.Timer;
import org.json.*;

public class WeatherApi extends JFrame {

    private final String API_KEY = "3c46b8c941a20a7420a128efe11ba586"; // Replace with your OpenWeather API key

    // GUI Components
    private JTextField cityField;
    private JButton searchButton, toggleThemeButton;
    private JLabel cityLabel, countryLabel, popLabel, regionLabel, flagLabel, tempLabel, feelsLabel, humidityLabel, conditionLabel, iconLabel, timeLabel, logoLabel, funFactLabel;
    private JTextArea tipsArea, forecastArea;
    private AnimationPanel animationPanel;
    private JPanel mainPanel;
    private boolean darkMode = false;
    private Timer timeTimer;

    public WeatherApi() {
        setTitle("🌤️ Weather Dashboard");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel with background image
        mainPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon bg = new ImageIcon("background.jpg");
                g.drawImage(bg.getImage(), 0, 0, getWidth(), getHeight(), this);
            }
        };
        add(mainPanel);

        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBounds(10, 10, 1160, 60);
        topPanel.setOpaque(false);
        logoLabel = new JLabel(new ImageIcon("weather_logo.png"));
        cityField = new JTextField(20);
        searchButton = new JButton("Search");
        toggleThemeButton = new JButton("Toggle Dark/Light");
        topPanel.add(logoLabel);
        topPanel.add(new JLabel("City:"));
        topPanel.add(cityField);
        topPanel.add(searchButton);
        topPanel.add(toggleThemeButton);
        mainPanel.add(topPanel);

        // Left Panel: City Info
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBounds(10, 80, 280, 650);
        leftPanel.setOpaque(false);
        leftPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.ORANGE, 2), "City Info"));
        cityLabel = new JLabel("City: ");
        countryLabel = new JLabel("Country: ");
        popLabel = new JLabel("Population: ");
        regionLabel = new JLabel("Region: ");
        flagLabel = new JLabel();
        timeLabel = new JLabel("Time: ");
        funFactLabel = new JLabel("Fun Fact: ");
        leftPanel.add(cityLabel); leftPanel.add(countryLabel); leftPanel.add(popLabel);
        leftPanel.add(regionLabel); leftPanel.add(flagLabel); leftPanel.add(timeLabel); leftPanel.add(funFactLabel);
        mainPanel.add(leftPanel);

        // Center Panel: Weather + Animation
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBounds(300, 80, 400, 650);
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.CYAN, 2), "Current Weather"));
        tempLabel = new JLabel("🌡️ Temperature: ");
        feelsLabel = new JLabel("🤔 Feels Like: ");
        humidityLabel = new JLabel("💧 Humidity: ");
        conditionLabel = new JLabel("⛅ Condition: ");
        iconLabel = new JLabel();
        animationPanel = new AnimationPanel();
        animationPanel.setPreferredSize(new Dimension(380, 380));
        centerPanel.add(tempLabel); centerPanel.add(feelsLabel); centerPanel.add(humidityLabel);
        centerPanel.add(conditionLabel); centerPanel.add(iconLabel); centerPanel.add(animationPanel);
        mainPanel.add(centerPanel);

        // Right Panel: Tips + Forecast
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBounds(710, 80, 460, 650);
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.MAGENTA, 2), "Tips & Forecast"));

        tipsArea = new JTextArea(10, 30);
        tipsArea.setLineWrap(true);
        tipsArea.setWrapStyleWord(true);
        tipsArea.setEditable(false);
        tipsArea.setBorder(new LineBorder(Color.GRAY));
        JScrollPane tipsScroll = new JScrollPane(tipsArea);

        forecastArea = new JTextArea(12, 30);
        forecastArea.setLineWrap(true);
        forecastArea.setWrapStyleWord(true);
        forecastArea.setEditable(false);
        forecastArea.setBorder(new LineBorder(Color.GRAY));
        JScrollPane forecastScroll = new JScrollPane(forecastArea);

        rightPanel.add(new JLabel("Tips:")); rightPanel.add(tipsScroll);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(new JLabel("Next 6 Hours Forecast:")); rightPanel.add(forecastScroll);
        mainPanel.add(rightPanel);

        // Button actions
        searchButton.addActionListener(e -> fetchWeather(cityField.getText().trim()));
        toggleThemeButton.addActionListener(e -> toggleTheme());

        // Timer to update time & sun/moon
        timeTimer = new Timer(1000, e -> updateTime());
        timeTimer.start();

        setVisible(true);
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        Color fg = darkMode ? Color.WHITE : Color.BLACK;
        cityLabel.setForeground(fg); countryLabel.setForeground(fg);
        popLabel.setForeground(fg); regionLabel.setForeground(fg);
        tempLabel.setForeground(fg); feelsLabel.setForeground(fg);
        humidityLabel.setForeground(fg); conditionLabel.setForeground(fg);
        tipsArea.setForeground(fg); forecastArea.setForeground(fg);
        timeLabel.setForeground(fg); funFactLabel.setForeground(fg);
    }

    private void updateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss, dd MMM yyyy");
        timeLabel.setText("Time: " + sdf.format(new Date()));
        animationPanel.setTime(new Date());
    }

    private JSONObject getJSON(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder json = new StringBuilder(); String line;
        while ((line = reader.readLine()) != null) json.append(line);
        reader.close();
        return new JSONObject(json.toString());
    }

    private JSONArray getJSONArray(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder json = new StringBuilder(); String line;
        while ((line = reader.readLine()) != null) json.append(line);
        reader.close();
        return new JSONArray(json.toString());
    }

    private void fetchWeather(String city) {
        if (city.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter a city!"); return; }
        try {
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";
            JSONObject obj = getJSON(urlString);
            JSONObject main = obj.getJSONObject("main");
            JSONArray weatherArr = obj.getJSONArray("weather");
            JSONObject weather = weatherArr.getJSONObject(0);

            String cityName = obj.getString("name");
            String country = obj.getJSONObject("sys").getString("country");
            double temp = main.getDouble("temp");
            double feels = main.getDouble("feels_like");
            int humidity = main.getInt("humidity");
            String condition = weather.getString("main");
            String iconCode = weather.getString("icon");

            cityLabel.setText("City: " + cityName); countryLabel.setText("Country: " + country);
            tempLabel.setText("🌡️ Temperature: " + temp + " °C");
            feelsLabel.setText("🤔 Feels Like: " + feels + " °C");
            humidityLabel.setText("💧 Humidity: " + humidity + "%");
            conditionLabel.setText("⛅ Condition: " + condition);

            // Country info
            try {
                JSONArray countryArr = getJSONArray("https://restcountries.com/v3.1/alpha/" + country);
                JSONObject countryObj = countryArr.getJSONObject(0);
                int population = countryObj.optInt("population", 0);
                String region = countryObj.optString("region", "N/A");
                popLabel.setText("Population: " + (population > 0 ? population : "N/A"));
                regionLabel.setText("Region: " + region);
                funFactLabel.setText(population>0 && population<50000000?"Fun Fact: Gold Country 🌟":"Fun Fact: Standard Country");
                String flagUrl = countryObj.getJSONObject("flags").getString("png");
                ImageIcon flag = new ImageIcon(new URL(flagUrl));
                flagLabel.setIcon(new ImageIcon(flag.getImage().getScaledInstance(50,30,Image.SCALE_SMOOTH)));
            } catch(Exception ex){
                popLabel.setText("Population: N/A"); regionLabel.setText("Region: N/A"); flagLabel.setIcon(null);
                funFactLabel.setText("Fun Fact: Everything is good to go ✅");
            }

            // Health/weather tips
            StringBuilder tips = new StringBuilder();
            if(temp>=30) tips.append("🌞 It's hot! Use sunscreen.\n");
            if(temp<=10) tips.append("🥶 Cold weather, wear warm clothes.\n");
            if(humidity>=70) tips.append("💦 Humid! Moisturize your skin.\n");
            if(condition.toLowerCase().contains("rain")) tips.append("☔ Carry an umbrella.\n");
            if(condition.toLowerCase().contains("snow")) tips.append("❄️ Wear warm gloves.\n");
            if(condition.toLowerCase().contains("cloud")) tips.append("☁️ Partly cloudy, plan accordingly.\n");
            if(tips.length()==0) tips.append("✅ Weather is pleasant. Everything is good to go!");
            tipsArea.setText(tips.toString());

            // Forecast next 6 hours
            String forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?q=" + city + "&appid=" + API_KEY + "&units=metric";
            JSONObject forecastObj = getJSON(forecastUrl);
            JSONArray list = forecastObj.getJSONArray("list");
            StringBuilder forecastText = new StringBuilder();
            for(int i=0;i<6;i++){
                JSONObject hour = list.getJSONObject(i);
                String dt = hour.getString("dt_txt");
                double t = hour.getJSONObject("main").getDouble("temp");
                String cond = hour.getJSONArray("weather").getJSONObject(0).getString("main");
                forecastText.append(dt + " - " + t + " °C - " + cond + "\n");
            }
            forecastArea.setText(forecastText.toString());

            // Animation
            animationPanel.setWeather(condition, temp);

        } catch(Exception e) {
            JOptionPane.showMessageDialog(this,"City not found or API error!");
            e.printStackTrace();
        }
    }

    // Animation Panel
    class AnimationPanel extends JPanel {
        private String weather = "";
        private double temperature = 25;
        private Date time = new Date();
        private java.util.List<Particle> particles = new ArrayList<>();
        private Timer timer;
        private Random r = new Random();

        public AnimationPanel() {
            setOpaque(false);
            timer = new Timer(50, e -> updateAnimation());
            timer.start();
        }

        public void setWeather(String weather,double temp){
            this.weather = weather.toLowerCase();
            this.temperature = temp;
            particles.clear();
            if(weather.toLowerCase().contains("rain")) generateParticles(150,"rain");
            if(weather.toLowerCase().contains("snow")) generateParticles(150,"snow");
            if(weather.toLowerCase().contains("clear") && temp>=30) generateParticles(100,"crystal");
        }

        public void setTime(Date t){ this.time=t; repaint(); }

        private void generateParticles(int count,String type){
            for(int i=0;i<count;i++) particles.add(new Particle(type,getWidth(),getHeight()));
        }

        private void updateAnimation(){
            for(Particle p:particles) p.update(getWidth(),getHeight());
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            int panelWidth = getWidth();
            int x = 0; // Initialize x to avoid compilation error
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

            // Sun / Moon
            if(hour>=6 && hour<=18 && weather.contains("clear")){ // Sun
                x = (int)((hour-6)/12.0*panelWidth);
                g2.drawImage(new ImageIcon("sun.png").getImage(), x, 50, 60, 60, null);
            }else if(hour<6 || hour>18){ // Moon
                x = (int)((hour>=18?hour-18:hour+6)/12.0*panelWidth);
                g2.drawImage(new ImageIcon("moon.png").getImage(), x, 50, 60, 60, null);
            }

            // Semi-transparent clouds
            g2.setColor(new Color(255,255,255,100));
            g2.fillOval((x+50)%panelWidth, 70, 80,40);
            g2.fillOval((x+120)%panelWidth, 100, 100,50);

            // Draw particles
            for(Particle p:particles) p.draw(g2,this);
        }
    }

    // Particle class
    class Particle{
        String type;
        double x,y,dy,dx;
        Random r = new Random();
        public Particle(String type,int width,int height){
            this.type=type;
            x = r.nextInt(Math.max(width,1)); 
            y = r.nextInt(Math.max(height,1));
            dy = 1 + r.nextDouble()*3;
            dx = r.nextDouble()*2-1;
        }
        public void update(int width,int height){
            x+=dx; y+=dy;
            if(y>height) y=0;
            if(x>width) x=0; if(x<0) x=width;
        }
        public void draw(Graphics2D g,JPanel panel){
            ImageIcon img = null;
            switch(type){
                case "rain": img = new ImageIcon("raindrop.png"); break;
                case "snow": img = new ImageIcon("raindrop.png"); break;
                case "crystal": img = new ImageIcon("sun.png"); break;
            }
            if(img!=null) g.drawImage(img.getImage(),(int)x,(int)y,15,15,panel);
        }
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new WeatherApi());
    }
}


