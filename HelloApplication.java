package com.example.nn;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;



public class HelloApplication extends Application {
    public ProgressBar bar;
    public String aload = null;
    public String adown = null;
    public void Actdown() {
        Stage stage = new Stage();
        stage.setTitle("Выберите имя");
        TextField txt = new TextField("Имя файла");
        Button ok = new Button("OK");
        BorderPane root = new BorderPane(txt);
        Insets top = new Insets(0, 10, 0, 10);
        root.setMargin(txt, top);
        root.setRight(ok);
        Insets bot = new Insets(37, 10, 0, 0);
        ok.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                stage.close();
                JFileChooser openfile = new JFileChooser();
                openfile.setFileSelectionMode(openfile.DIRECTORIES_ONLY);
                int abc = openfile.showDialog(null, "Сохранить файл");
                {
                    if (abc == JFileChooser.APPROVE_OPTION) {
                        File file = openfile.getSelectedFile();
                        adown = file.getAbsolutePath() + "//" + txt.getText() + ".jpg";
                    }
                }
            }
        });
        root.setMargin(ok, bot);
        Scene scene = new Scene(root, 200, 100);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

    } // кнопка сохранить

    public void Actload() {
        File file;
        JFileChooser openfile = new JFileChooser();
        int abc = openfile.showDialog(null, "Загрузить файл");
        if (abc == JFileChooser.APPROVE_OPTION) {
            file = openfile.getSelectedFile();
            if (ras(file.getAbsolutePath()).equals("jpg") || ras(file.getAbsolutePath()).equals("png"))
                aload = file.getAbsolutePath();
            else {
                Stage stage = new Stage();
                stage.setTitle("Ошибка");
                String txt;
                txt ="Невереный формат файла";
                Text t1 = new Text(txt);
                t1.setLayoutY(50);
                t1.setLayoutX(30);
                Group group = new Group(t1);
                Scene scene = new Scene(group,200,100);
                stage.setScene(scene);
                stage.show();
            }
        }
    } // кнопка загрузки

    public void Actstart() throws IOException {
        Stage stage = new Stage();
        stage.setTitle("Ошибка");
        String txt;
        if (aload == null){
            txt ="Выберите файл загрузки";
            Text t1 = new Text(txt);
            t1.setLayoutY(50);
            t1.setLayoutX(30);
            Group group = new Group(t1);
            Scene scene = new Scene(group,200,100);
            stage.setScene(scene);
            stage.show();
            return;
        }
        if (adown == null){
            txt ="Выберите место сохранения";
            Text t1 = new Text(txt);
            t1.setLayoutY(50);
            t1.setLayoutX(27);
            Group group = new Group(t1);
            Scene scene = new Scene(group,200,100);
            stage.setScene(scene);
            stage.show();
            return;
        }
        if (aload != null && adown != null)
            new Thread(() ->{
                try{
                    algr(aload,adown);
                } catch (IOException e){}
            }).start();
    } // кнопка старта

    @Override
    public void start(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("ABRA");
        stage.setResizable(false);
        stage.show();
    }

    public void algr(String input, String output) throws IOException {
        System.out.println("start");
        Random random = new Random();
        float[][] masW1 = new float[128][243]; //массив весов первого слоя
        float[][] masW2 = new float[12][128]; //массив весов второго слоя
        for (int i = 0; i < 128; i++) {
            for (int j = 0; j < 243; j++) {
                masW1[i][j] = random.nextFloat() + random.nextFloat() - 1;
            }
        } //заполняем массив весов первого слоя
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 128; j++) {
                masW2[i][j] = random.nextFloat() + random.nextFloat() - 1;
            }
        } //заполняем массив весов второго слоя
        float[] insig = new float[243]; //входные сигналы
        float[] layer = new float[128]; // уровень 1
        float[] outsig = new float[12]; //выходные сигналы
        float[] test = new float[12];
        for (int num = 0; num < 1; num++) {
            String sourceInp = input;
            File inputFile = new File(sourceInp);
            BufferedImage image = ImageIO.read(inputFile);
            BufferedImage result = new BufferedImage(image.getWidth() * 2, image.getHeight() * 2, 5);
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    int i1 = 0;
                    for (int netx = -4; netx <= 4; netx++) {
                        for (int nety = -4; nety <= 4; nety++) {
                            if ((netx + x > 0) && (netx + x < image.getWidth()) && (nety + y > 0) && (nety + y < image.getHeight())) {
                                java.awt.Color pix = new java.awt.Color(image.getRGB(netx + x, nety + y));
                                insig[i1] = (float) pix.getRed() / 255;
                                insig[i1 + 1] = (float) pix.getGreen() / 255;
                                insig[i1 + 2] = (float) pix.getBlue() / 255;
                                i1 += 3;
                            } else {
                                insig[i1] = 0;
                                insig[i1 + 1] = 0;
                                insig[i1 + 2] = 0;
                                i1 += 3;
                            }
                        }
                    } // заполняем входные веса
                    for (int i = 0; i < 128; i++) {
                        for (int j = 0; j < 243; j++) {
                            layer[i] += insig[j] * masW1[i][j];
                        }
                        layer[i] = (float) (1 / (1 + Math.pow(Math.E, -1 * layer[i])));
                    } // заполняем скрытый уровень
                    for (int i = 0; i < 12; i++) {
                        outsig[i] = 0;
                        for (int j = 0; j < 128; j++) {
                            outsig[i] += layer[j] * masW2[i][j];
                        }
                        outsig[i] = (float) (1 / (1 + Math.pow(Math.E, -1 * outsig[i])));
                    } // заполняем выходной уровень
                    {
                        java.awt.Color color1 = new java.awt.Color((int) ((outsig[0]) * 255), (int) ((outsig[1]) * 255), (int) ((outsig[2] * 255)));
                        result.setRGB(2 * x, 2 * y, color1.getRGB());
                        java.awt.Color color2 = new java.awt.Color((int) ((outsig[3]) * 255), (int) ((outsig[4]) * 255), (int) ((outsig[5] * 255)));
                        result.setRGB(2 * x + 1, 2 * y, color2.getRGB());
                        java.awt.Color color3 = new java.awt.Color((int) ((outsig[6]) * 255), (int) ((outsig[7]) * 255), (int) ((outsig[8] * 255)));
                        result.setRGB(2 * x, 2 * y + 1, color3.getRGB());
                        java.awt.Color color4 = new java.awt.Color((int) ((outsig[9]) * 255), (int) ((outsig[10]) * 255), (int) ((outsig[11] * 255)));
                        result.setRGB(2 * x + 1, 2 * y + 1, color4.getRGB());
                    }// закрасили пиксели
                    float percent = ((float) x * (float) image.getHeight() + (float) y) / ((float) image.getHeight() * (float) image.getWidth());
                    Platform.runLater(() ->  bar.setProgress(percent));
                    System.out.println(bar.getProgress()+" "+ percent);
                }
            }
            File outputFile = new File(output);
            ImageIO.write(result, "jpg", outputFile);
        }
    }

    public static int znak(float a) {
        if (a > 0) return 1;
        if (a < 0) return -1;
        return 0;
    }

    public static String ras(String input) {
        int i = input.lastIndexOf('.');
        input = input.substring(i + 1);
        return input;
    }

    public static void main(String[] args) throws IOException {
        launch();
    }
}




<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.scene.control.*?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.text.*?>

<Pane maxHeight="-Infinity" maxWidth="-Infinity" minHeight="-Infinity" minWidth="-Infinity" prefHeight="311.0" prefWidth="441.0" xmlns="http://javafx.com/javafx/11.0.2" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.example.nn.HelloApplication">
   <children>
      <Button layoutX="186.0" layoutY="97.0" mnemonicParsing="false" onAction="#Actstart" prefHeight="51.0" prefWidth="69.0" text="START" />
      <ProgressBar fx:id="bar" layoutX="53.0" layoutY="233.0" prefHeight="25.0" prefWidth="240.0" progress="0.0" />
      <Button layoutX="313.0" layoutY="233.0" mnemonicParsing="false" onAction="#Actload" prefHeight="25.0" prefWidth="76.0" text="Загрузить" />
      <Button layoutX="313.0" layoutY="265.0" mnemonicParsing="false" onAction="#Actdown" prefHeight="25.0" prefWidth="76.0" text="Сохранить" />
      <Label layoutX="85.0" layoutY="263.0" prefHeight="25.0" prefWidth="86.0" text="Увеличить в:" textAlignment="CENTER">
         <font>
            <Font size="13.0" />
         </font>
      </Label>
      <TextField layoutX="171.0" layoutY="263.0" prefHeight="25.0" prefWidth="50.0" promptText="2.0">
         <font>
            <Font size="13.0" />
         </font>
      </TextField>
   </children>
</Pane>

