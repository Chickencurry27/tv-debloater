package com.tvhome.launcher;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Centered row of square HDMI tiles. Only the ports listed in CUSTOM are shown. */
final class InputsRow extends LinearLayout {
    // {name, icon}, keyed by the TV's own label for the port. Edit and rebuild to change.
    private static final java.util.Map<String, String[]> CUSTOM = new java.util.HashMap<>();
    static {
        CUSTOM.put("HDMI 1", new String[]{"Xbox", "xbox"});
        CUSTOM.put("HDMI 2", new String[]{"TV", "tv"});
        CUSTOM.put("HDMI 3", new String[]{"SNES", "snes"});
    }

    InputsRow(Context ctx) {
        super(ctx);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);
        setClipChildren(false);
        setClipToPadding(false);
        DockView.styleBar(this, ctx.getResources().getDisplayMetrics().density);
    }

    /** Rebuild the tiles; returns how many there are. */
    int refresh() {
        removeAllViews();
        final Context ctx = getContext();
        final TvInputManager tim = (TvInputManager) ctx.getSystemService(Context.TV_INPUT_SERVICE);
        List<TvInputInfo> inputs = new ArrayList<>();
        if (tim != null) {
            for (TvInputInfo i : tim.getTvInputList()) {
                // hardware HDMI ports only (id ends in /HW<n>); CEC child devices end in /HDMI<n>
                if (i.getType() == TvInputInfo.TYPE_HDMI && i.isPassthroughInput() && i.getId().matches(".*/HW\\d+")) {
                    inputs.add(i);
                }
            }
        }
        Collections.sort(inputs, new Comparator<TvInputInfo>() {
            @Override public int compare(TvInputInfo a, TvInputInfo b) { return a.getId().compareTo(b.getId()); }
        });
        for (final TvInputInfo info : inputs) {
            CharSequence custom = info.loadCustomLabel(ctx);
            CharSequence label = custom != null && custom.length() > 0 ? custom : info.loadLabel(ctx);
            final int state = tim.getInputState(info.getId());
            String[] cfg = CUSTOM.get(label.toString());
            if (cfg == null) continue;
            addView(tile(cfg[0], cfg[1],
                    state == TvInputManager.INPUT_STATE_DISCONNECTED, new OnClickListener() {
                @Override public void onClick(View v) {
                    Intent i = new Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(info.getId()));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try { ctx.startActivity(i); } catch (Exception ignored) { }
                }
            }));
        }
        // keep focus inside the row at both ends instead of jumping to the dock
        int n = getChildCount();
        if (n > 0) {
            View first = getChildAt(0), last = getChildAt(n - 1);
            first.setNextFocusLeftId(first.getId());
            last.setNextFocusRightId(last.getId());
            for (int c = 0; c < n; c++) getChildAt(c).setNextFocusUpId(getChildAt(c).getId());
        }
        setVisibility(n > 0 ? VISIBLE : GONE);
        return n;
    }

    private View tile(String name, String icon, boolean dim, OnClickListener click) {
        final Context ctx = getContext();
        final float d = ctx.getResources().getDisplayMetrics().density;
        final ImageView t = new ImageView(ctx);
        int color = 0xCC1B1B1F, pad = 13;
        if ("xbox".equals(icon)) {
            color = 0xFF107C10;
            pad = 10;
            t.setImageBitmap(logo(icon));
            t.setColorFilter(Color.WHITE); // the logo file is black
        } else if ("snes".equals(icon)) {
            color = 0xFFD8D8DC;
            pad = 9;
            t.setImageBitmap(logo(icon));
        } else {
            t.setImageDrawable(InputIcons.create(icon));
        }
        int p = (int) (pad * d);
        t.setPadding(p, p, p, p);
        t.setBackground(DockView.tileBg(color, d));
        t.setContentDescription(name);
        t.setId(View.generateViewId());
        t.setFocusable(true);
        t.setClickable(true);
        t.setOnClickListener(click);
        t.setAlpha(dim ? 0.6f : 1f);
        LayoutParams lp = new LayoutParams((int) (58 * d), (int) (58 * d));
        lp.setMargins((int) (5 * d), 0, (int) (5 * d), 0);
        t.setLayoutParams(lp);
        DockView.styleFocus(t, d);
        return t;
    }

    private Bitmap logo(String name) {
        try (InputStream in = getContext().getAssets().open("inputs/" + name + ".png")) {
            return BitmapFactory.decodeStream(in);
        } catch (IOException e) {
            return null; // tile stays usable, just without a picture
        }
    }
}
