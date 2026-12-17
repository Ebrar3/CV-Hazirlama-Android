package com.ebrar.cvhazirlama;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * Dinamik Yayın Alıcısı (BroadcastReceiver) bileşeni.
 * Uygulama içerisinde bir CV PDF başarıyla oluşturulduğunda gönderilen özel
 * yayını (ACTION_PDF_OLUSTURULDU) yakalar ve kullanıcıya anlık geri bildirim verir.
 */
public class CvPdfBroadcastReceiver extends BroadcastReceiver {

    public static final String ACTION_PDF_OLUSTURULDU = "com.ebrar.cvhazirlama.ACTION_PDF_OLUSTURULDU";
    public static final String EXTRA_DOSYA_ADI = "extra_dosya_adi";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && ACTION_PDF_OLUSTURULDU.equals(intent.getAction())) {
            String dosyaAdi = intent.getStringExtra(EXTRA_DOSYA_ADI);
            if (dosyaAdi == null || dosyaAdi.isEmpty()) {
                dosyaAdi = "CV.pdf";
            }
            Toast.makeText(
                    context,
                    "Yayın Alıcısı Bildirimi: " + dosyaAdi + " başarıyla arşivlendi!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
