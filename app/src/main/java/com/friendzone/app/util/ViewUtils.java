package com.friendzone.app.util;

import android.view.View;
import android.widget.ImageView;
import com.friendzone.app.R;

public class ViewUtils {
    public static void applyFrame(ImageView ivFrame, String frameId) {
        if (ivFrame == null) return;
        if (frameId == null || frameId.isEmpty()) {
            ivFrame.setVisibility(View.GONE);
            return;
        }
        ivFrame.setVisibility(View.VISIBLE);
        switch (frameId) {
            case "frame_legendary": case "frame_founder": case "frame_memory_king":
                ivFrame.setImageResource(R.drawable.frame_ring_legendary);
                break;
            case "frame_galaxy": case "frame_gold": case "frame_word_master":
            case "frame_speed_king":
                ivFrame.setImageResource(R.drawable.frame_ring_epic);
                break;
            case "frame_social": case "frame_arcade": case "frame_sticker":
                ivFrame.setImageResource(R.drawable.frame_ring_rare);
                break;
            default:
                ivFrame.setImageResource(R.drawable.frame_ring_common);
                break;
        }
    }
}
