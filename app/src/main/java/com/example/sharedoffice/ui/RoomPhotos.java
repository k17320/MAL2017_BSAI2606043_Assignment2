package com.example.sharedoffice.ui;

import android.content.Context;
import android.widget.ImageView;

import com.example.sharedoffice.R;

import java.util.Locale;

/**
 * Shows the photo of a room. The picture is found by the room's name, so adding a photo needs
 * NO code change: put a file called meeting_room_1.jpg (or .png) in res/drawable-nodpi.
 *   "Meeting Room 1" -> meeting_room_1      "Seminar Room 2" -> seminar_room_2
 * If there is no file yet, a grey placeholder with a picture icon is shown.
 */
public final class RoomPhotos {
    private RoomPhotos() {}

    /** "Meeting Room 1" -> "meeting_room_1" (lower case, letters/digits/underscores only). */
    public static String resourceName(String roomName) {
        return roomName.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }

    public static void bind(ImageView view, String roomName) {
        Context c = view.getContext();
        int resId = 0;
        if (roomName != null && !roomName.isEmpty()) {
            resId = c.getResources().getIdentifier(resourceName(roomName), "drawable", c.getPackageName());
        }
        if (resId != 0) {
            view.setScaleType(ImageView.ScaleType.CENTER_CROP);
            view.setImageResource(resId);
            view.setContentDescription("Photo of " + roomName);
        } else {
            view.setScaleType(ImageView.ScaleType.CENTER);
            view.setImageResource(R.drawable.ic_image_placeholder);
            view.setContentDescription(roomName == null ? "Room photo" : "No photo yet for " + roomName);
        }
    }
}
