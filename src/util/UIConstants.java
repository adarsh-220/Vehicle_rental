package util;

import java.awt.Color;
import java.awt.Font;

/**
 * UIConstants — single source of truth for all visual design tokens.
 *
 * Centralising colours, fonts, and spacing here prevents scattered
 * hard-coded values across Swing panels and makes the look-and-feel
 * trivially adjustable from one place.
 */
public final class UIConstants {

    /** Private constructor — pure constants class, never instantiated. */
    private UIConstants() {}

    // ------------------------------------------------------------------ //
    //  Colour palette                                                      //
    // ------------------------------------------------------------------ //

    /** Deep navy sidebar background. */
    public static final Color SIDEBAR_BG       = new Color(15, 23, 42);
    /** Slightly lighter navy for hover/selection state in sidebar. */
    public static final Color SIDEBAR_HOVER    = new Color(30, 41, 59);
    /** Accent teal used for the active nav item and action buttons. */
    public static final Color ACCENT           = new Color(99, 179, 237);
    /** Bright accent for primary buttons. */
    public static final Color BUTTON_PRIMARY   = new Color(66, 153, 225);
    /** Hover state for primary buttons. */
    public static final Color BUTTON_HOVER     = new Color(49, 130, 206);
    /** Danger red for delete actions. */
    public static final Color DANGER           = new Color(229, 62, 62);
    /** Warning amber for edit actions. */
    public static final Color WARNING          = new Color(236, 153, 75);

    /** Main content area background. */
    public static final Color CONTENT_BG       = new Color(241, 245, 249);
    /** Card / panel background (white-ish). */
    public static final Color CARD_BG          = new Color(255, 255, 255);
    /** Subtle border colour for cards. */
    public static final Color CARD_BORDER      = new Color(226, 232, 240);

    /** Primary text on light backgrounds. */
    public static final Color TEXT_PRIMARY     = new Color(30, 41, 59);
    /** Muted secondary text. */
    public static final Color TEXT_SECONDARY   = new Color(100, 116, 139);
    /** White text used on dark sidebar and buttons. */
    public static final Color TEXT_LIGHT       = new Color(248, 250, 252);
    /** Sidebar nav item text (slightly dimmed). */
    public static final Color SIDEBAR_TEXT     = new Color(148, 163, 184);

    /** Green pill: vehicle available. */
    public static final Color STATUS_AVAILABLE = new Color(34, 197, 94);
    /** Red pill: vehicle rented. */
    public static final Color STATUS_RENTED    = new Color(239, 68, 68);

    /** Alternating table row colour (even rows). */
    public static final Color TABLE_ROW_EVEN   = new Color(255, 255, 255);
    /** Alternating table row colour (odd rows). */
    public static final Color TABLE_ROW_ODD    = new Color(248, 250, 252);
    /** Table header background. */
    public static final Color TABLE_HEADER_BG  = new Color(51, 65, 85);
    /** Table header text. */
    public static final Color TABLE_HEADER_FG  = new Color(248, 250, 252);

    /** Inline validation error text shown below form fields. */
    public static final Color ERROR_TEXT       = new Color(220, 38, 38);

    // ------------------------------------------------------------------ //
    //  Fonts                                                              //
    // ------------------------------------------------------------------ //

    /** Primary UI font used for body text, labels, and table cells. */
    public static final Font FONT_BODY         = new Font("Segoe UI", Font.PLAIN, 13);
    /** Slightly larger font for section headings and form labels. */
    public static final Font FONT_HEADING      = new Font("Segoe UI", Font.BOLD, 15);
    /** Large title font for panel headers. */
    public static final Font FONT_TITLE        = new Font("Segoe UI", Font.BOLD, 20);
    /** Small font for badges, pills, and muted captions. */
    public static final Font FONT_SMALL        = new Font("Segoe UI", Font.PLAIN, 11);
    /** Dashboard stat number font. */
    public static final Font FONT_STAT_NUMBER  = new Font("Segoe UI", Font.BOLD, 28);
    /** Dashboard stat label font. */
    public static final Font FONT_STAT_LABEL   = new Font("Segoe UI", Font.PLAIN, 12);
    /** Sidebar item font. */
    public static final Font FONT_SIDEBAR      = new Font("Segoe UI", Font.PLAIN, 13);
    /** Active sidebar item font (bold). */
    public static final Font FONT_SIDEBAR_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    // ------------------------------------------------------------------ //
    //  Spacing / sizing                                                   //
    // ------------------------------------------------------------------ //

    /** Standard gap between form rows. */
    public static final int GAP_SMALL  =  8;
    /** Standard gap between card/section elements. */
    public static final int GAP_MEDIUM = 16;
    /** Large gap for section separations. */
    public static final int GAP_LARGE  = 24;

    /** Width of the left navigation sidebar in pixels. */
    public static final int SIDEBAR_WIDTH  = 200;
    /** Corner radius for rounded card panels. */
    public static final int CARD_RADIUS    = 12;
    /** Pill badge height. */
    public static final int PILL_HEIGHT    = 20;

    /** Minimum application window width. */
    public static final int MIN_WIDTH  = 1100;
    /** Minimum application window height. */
    public static final int MIN_HEIGHT =  680;
}
