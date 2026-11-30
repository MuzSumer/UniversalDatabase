package org.universal.model.dialog;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaActionSound;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.preference.PreferenceManager;
import android.speech.tts.TextToSpeech;
import android.view.SoundEffectConstants;
import android.view.View;


import org.universal.model.R;

import java.util.Locale;

public final class Voice {


    static boolean aloud = false;
    static String prevSubject = "";

    static TextToSpeech tts;


    public static boolean isAloud() { return aloud; }

    public static void setup(Context context) {



        // voice
        tts = new TextToSpeech(context, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    int result = tts.setLanguage(Locale.GERMAN);

                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {

                    }
                }
            }
        });

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        aloud = preferences.getBoolean("voice", false);

        if (sound == null) {
            sound = new MediaActionSound();
            sound.load(MediaActionSound.SHUTTER_CLICK);
        }

        //say(context.getString(R.string.voice_loud));
    }




    public static void say(String subject) {

        if (tts == null) return;

        tts.speak(subject, TextToSpeech.QUEUE_FLUSH, null, null);
        //Toast.makeText(getContext(), subject, Toast.LENGTH_SHORT).show();
    }

    public static void speak(String subject) {
        if (subject.equals(prevSubject)) return;

        prevSubject = subject;

        if (!aloud) return;

        say(subject);
    }

    public static void toggleAloud(Context context) {
        if (aloud) say(context.getString(R.string.voice_quiet));
        else say(context.getString(R.string.voice_loud));

        aloud = !aloud;

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("voice", aloud);

        editor.apply();
    }


    public static void shake(Context context) {
        shake(context, 100);
    }

    public static void shake(Context context, long milliseconds) {
        if (context == null) return;

        Vibrator vibrator;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = (vibratorManager != null) ? vibratorManager.getDefaultVibrator() : null;
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }

        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    static MediaActionSound sound = null;

    public static void shutterClick() {
        if (sound == null) {
            sound = new MediaActionSound();
            sound.load(MediaActionSound.SHUTTER_CLICK);
        }
        sound.play(MediaActionSound.SHUTTER_CLICK);
    }



    public static void click(Context context) {
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            // Standard keyboard keypress sound
            audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD);

            // Alternatively with custom volume (0.0 to 1.0, or -1.0 for system default):
            // audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 1.0f);
        }
    }

    public static void click(View view) {
        view.playSoundEffect(SoundEffectConstants.CLICK);
    }


}
