package com.friendzone.app.util;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import java.util.function.Consumer;

/** Veido pielāgotu kartes marķieri ar profila attēlu un rāmja gredzenu. */
public class MarkerIconHelper {

    private static final int PHOTO_DP   = 48;
    private static final int BORDER_DP  = 4;
    private static final int TAIL_DP    = 12;

    public static void load(Context ctx, String photoUrl, String frameId,
                            String displayName, Consumer<BitmapDescriptor> cb) {
        int photo  = dp(ctx, PHOTO_DP);
        int border = dp(ctx, BORDER_DP);
        int tail   = dp(ctx, TAIL_DP);
        int ring   = ringColor(frameId);

        if (photoUrl != null && !photoUrl.isEmpty()) {
            Glide.with(ctx.getApplicationContext())
                .asBitmap().load(photoUrl).circleCrop()
                .into(new CustomTarget<Bitmap>(photo, photo) {
                    @Override public void onResourceReady(@NonNull Bitmap bmp,
                                                         @Nullable Transition<? super Bitmap> t) {
                        cb.accept(build(bmp, ring, photo, border, tail));
                    }
                    @Override public void onLoadFailed(@Nullable Drawable e) {
                        cb.accept(build(initialsCircle(displayName, photo, ring), ring, photo, border, tail));
                    }
                    @Override public void onLoadCleared(@Nullable Drawable p) {}
                });
        } else {
            cb.accept(build(initialsCircle(displayName, photo, ring), ring, photo, border, tail));
        }
    }

    private static BitmapDescriptor build(Bitmap photo, int ring, int photoSz, int border, int tail) {
        int total = photoSz + border * 2 + tail;
        int full  = photoSz + border * 2;
        Bitmap out    = Bitmap.createBitmap(full, total, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        // Ring (outer circle)
        Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setColor(ring);
        ringPaint.setShadowLayer(4, 0, 2, 0x55000000);
        canvas.drawCircle(full / 2f, full / 2f, full / 2f, ringPaint);

        // White separator
        Paint white = new Paint(Paint.ANTI_ALIAS_FLAG);
        white.setColor(Color.WHITE);
        canvas.drawCircle(full / 2f, full / 2f, full / 2f - border * 0.4f, white);

        // Photo (clipped circle)
        Paint photoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Bitmap scaled = Bitmap.createScaledBitmap(photo, photoSz, photoSz, true);
        canvas.drawBitmap(scaled, border, border, photoPaint);
        scaled.recycle();

        // Pin tail triangle
        Paint tail1 = new Paint(Paint.ANTI_ALIAS_FLAG);
        tail1.setColor(ring);
        Path path = new Path();
        float cx = full / 2f;
        path.moveTo(cx - dp2(tail * 0.55f), full - dp2(tail * 0.2f));
        path.lineTo(cx + dp2(tail * 0.55f), full - dp2(tail * 0.2f));
        path.lineTo(cx, total);
        path.close();
        canvas.drawPath(path, tail1);

        return BitmapDescriptorFactory.fromBitmap(out);
    }

    private static Bitmap initialsCircle(String name, int size, int ring) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c   = new Canvas(bmp);
        Paint bg   = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(darken(ring));
        c.drawCircle(size / 2f, size / 2f, size / 2f, bg);
        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(Color.WHITE);
        txt.setTextSize(size * 0.38f);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.DEFAULT_BOLD);
        String s = initials(name);
        c.drawText(s, size / 2f, size / 2f - (txt.descent() + txt.ascent()) / 2f, txt);
        return bmp;
    }

    private static String initials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        String i = String.valueOf(parts[0].charAt(0)).toUpperCase();
        if (parts.length >= 2) i += String.valueOf(parts[1].charAt(0)).toUpperCase();
        return i;
    }

    private static int ringColor(String frameId) {
        if (frameId == null) return 0xFF9E9E9E;
        switch (frameId) {
            case "frame_legendary": case "frame_founder": case "frame_memory_king":
                return 0xFFFFB300; // zelta
            case "frame_galaxy": case "frame_gold": case "frame_word_master": case "frame_speed_king":
                return 0xFF9C27B0; // violets
            case "frame_social": case "frame_arcade": case "frame_sticker":
                return 0xFF2196F3; // zils
            default:
                return 0xFF9E9E9E; // pelēks
        }
    }

    private static int darken(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] *= 0.65f;
        return Color.HSVToColor(hsv);
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    private static float dp2(float px) { return px; }
}
