package market;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

// Mini Market Uygulamasi - NTP dersi odevi
public class Main extends Application {

    private ObservableList<Urun> urunler = FXCollections.observableArrayList();
    private ObservableList<SepetUrunu> sepet = FXCollections.observableArrayList();

    private TableView<Urun> urunTablosu = new TableView<>();
    private TableView<SepetUrunu> sepetTablosu = new TableView<>(sepet);
    private Label toplamLabel = new Label("Toplam: 0,00 TL");

    @Override
    public void start(Stage stage) {
        // ornek urunler
        urunler.add(new Urun(1, "Ekmek", 10, 50));
        urunler.add(new Urun(2, "Süt 1L", 32.5, 30));
        urunler.add(new Urun(3, "Yumurta (10'lu)", 65, 20));
        urunler.add(new Urun(4, "Peynir", 180, 15));
        urunler.add(new Urun(5, "Makarna", 22, 60));
        urunler.add(new Urun(6, "Çay 500g", 120, 10));
        urunler.add(new Urun(7, "Kola 1L", 40, 35));
        urunler.add(new Urun(8, "Cips", 30, 3));

        // arama (ad icinde gecenleri gosteriyor)
        TextField arama = new TextField();
        arama.setPromptText("Ürün ara...");
        FilteredList<Urun> filtreli = new FilteredList<>(urunler, u -> true);
        arama.textProperty().addListener((obs, eski, yeni) -> {
            String aranan = yeni.trim().toLowerCase();
            filtreli.setPredicate(u -> u.getAd().toLowerCase().contains(aranan));
        });
        urunTablosu.setItems(filtreli);
        urunTablosu.setPlaceholder(new Label("Ürün bulunamadı"));

        // urun tablosu kolonlari
        TableColumn<Urun, String> adKol = new TableColumn<>("Ürün");
        adKol.setCellValueFactory(new PropertyValueFactory<>("ad"));
        TableColumn<Urun, Double> fiyatKol = new TableColumn<>("Fiyat");
        fiyatKol.setCellValueFactory(new PropertyValueFactory<>("fiyat"));
        paraFormati(fiyatKol);
        TableColumn<Urun, Integer> stokKol = new TableColumn<>("Stok");
        stokKol.setCellValueFactory(new PropertyValueFactory<>("stok"));
        urunTablosu.getColumns().add(adKol);
        urunTablosu.getColumns().add(fiyatKol);
        urunTablosu.getColumns().add(stokKol);

        // sepet tablosu kolonlari
        TableColumn<SepetUrunu, String> sAdKol = new TableColumn<>("Ürün");
        sAdKol.setCellValueFactory(new PropertyValueFactory<>("ad"));
        TableColumn<SepetUrunu, Integer> sAdetKol = new TableColumn<>("Adet");
        sAdetKol.setCellValueFactory(new PropertyValueFactory<>("adet"));
        TableColumn<SepetUrunu, Double> sToplamKol = new TableColumn<>("Toplam");
        sToplamKol.setCellValueFactory(new PropertyValueFactory<>("toplam"));
        paraFormati(sToplamKol);
        sepetTablosu.getColumns().add(sAdKol);
        sepetTablosu.getColumns().add(sAdetKol);
        sepetTablosu.getColumns().add(sToplamKol);
        sepetTablosu.setPlaceholder(new Label("Sepet boş"));

        // butonlar
        Spinner<Integer> adetSpinner = new Spinner<>(1, 100, 1);
        adetSpinner.setPrefWidth(80);
        Button ekleBtn = new Button("Sepete Ekle");
        Button cikarBtn = new Button("Seçileni Çıkar");
        Button temizleBtn = new Button("Sepeti Temizle");
        Button satinAlBtn = new Button("SATIN AL");
        satinAlBtn.setPrefHeight(40);

        ekleBtn.setOnAction(e -> sepeteEkle(adetSpinner.getValue()));

        // urune cift tiklayinca da sepete eklesin
        urunTablosu.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                sepeteEkle(adetSpinner.getValue());
            }
        });

        cikarBtn.setOnAction(e -> {
            SepetUrunu secilen = sepetTablosu.getSelectionModel().getSelectedItem();
            if (secilen == null) {
                uyari("Çıkarmak için sepetten bir ürün seçin!");
                return;
            }
            sepet.remove(secilen);
            toplamGuncelle();
        });

        temizleBtn.setOnAction(e -> {
            sepet.clear();
            toplamGuncelle();
        });

        satinAlBtn.setOnAction(e -> satinAl());

        // basliklar
        Label urunlerBaslik = new Label("Ürünler");
        Label sepetBaslik = new Label("Sepet");
        urunlerBaslik.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        sepetBaslik.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        toplamLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // yerlesim
        HBox ekleKutusu = new HBox(10, new Label("Adet:"), adetSpinner, ekleBtn);
        ekleKutusu.setAlignment(Pos.CENTER_LEFT);
        VBox sol = new VBox(8, urunlerBaslik, arama, urunTablosu, ekleKutusu);

        HBox sepetButonlari = new HBox(10, cikarBtn, temizleBtn);
        VBox sag = new VBox(8, sepetBaslik, sepetTablosu, sepetButonlari, toplamLabel, satinAlBtn);

        HBox root = new HBox(15, sol, sag);
        root.setPadding(new Insets(10));

        // pencere buyuyunce tablolar da buyusun
        VBox.setVgrow(urunTablosu, Priority.ALWAYS);
        VBox.setVgrow(sepetTablosu, Priority.ALWAYS);
        HBox.setHgrow(sol, Priority.ALWAYS);
        HBox.setHgrow(sag, Priority.ALWAYS);
        sol.setPrefWidth(400);
        sag.setPrefWidth(400);
        urunTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        sepetTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        satinAlBtn.setMaxWidth(Double.MAX_VALUE);

        stage.setTitle("Mini Market");
        stage.setScene(new Scene(root, 800, 500));
        stage.setMinWidth(650);
        stage.setMinHeight(400);
        stage.show();
    }

    // fiyatlari "32,50 TL" seklinde gostermek icin
    private <T> void paraFormati(TableColumn<T, Double> kolon) {
        kolon.setCellFactory(k -> new TableCell<T, Double>() {
            @Override
            protected void updateItem(Double deger, boolean bos) {
                super.updateItem(deger, bos);
                if (bos || deger == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f TL", deger));
                }
            }
        });
    }

    private void sepeteEkle(int adet) {
        Urun secilen = urunTablosu.getSelectionModel().getSelectedItem();
        if (secilen == null) {
            uyari("Önce bir ürün seçin!");
            return;
        }
        if (secilen.getStok() == 0) {
            uyari(secilen.getAd() + " stokta kalmadı!");
            return;
        }

        // urun sepette varsa adedini arttir
        for (SepetUrunu s : sepet) {
            if (s.getUrun() == secilen) {
                if (s.getAdet() + adet > secilen.getStok()) {
                    uyari("Yeterli stok yok! Stok: " + secilen.getStok()
                            + ", sepette: " + s.getAdet());
                    return;
                }
                s.setAdet(s.getAdet() + adet);
                sepetTablosu.refresh();
                toplamGuncelle();
                return;
            }
        }

        if (adet > secilen.getStok()) {
            uyari("Yeterli stok yok! Stok: " + secilen.getStok());
            return;
        }
        sepet.add(new SepetUrunu(secilen, adet));
        toplamGuncelle();
    }

    private double toplamHesapla() {
        double toplam = 0;
        for (SepetUrunu s : sepet) {
            toplam += s.getToplam();
        }
        return toplam;
    }

    private void toplamGuncelle() {
        toplamLabel.setText(String.format("Toplam: %.2f TL", toplamHesapla()));
    }

    private void satinAl() {
        if (sepet.isEmpty()) {
            uyari("Sepet boş!");
            return;
        }
        double toplam = toplamHesapla();

        // stoktan dus
        for (SepetUrunu s : sepet) {
            s.getUrun().setStok(s.getUrun().getStok() - s.getAdet());
        }
        sepet.clear();
        toplamGuncelle();
        urunTablosu.refresh();
        bilgi(String.format("Satış tamamlandı. Toplam: %.2f TL", toplam));
    }

    private void uyari(String yazi) {
        Alert a = new Alert(Alert.AlertType.WARNING, yazi);
        a.setTitle("Uyarı");
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void bilgi(String yazi) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, yazi);
        a.setTitle("Bilgi");
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
