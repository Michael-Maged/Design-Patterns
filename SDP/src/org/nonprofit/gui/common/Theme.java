package org.nonprofit.gui.common;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * The look of every screen: one stylesheet, kept here as text and loaded as a
 * {@code data:} URL. Plain {@code javac} does not copy .css files to the
 * output folder, so a stylesheet kept in Java always applies, from the
 * command line and from VS Code alike.
 *
 * Style classes to use in a screen: {@code screen}, {@code screen-title},
 * {@code screen-subtitle}, {@code section}, {@code section-title},
 * {@code toolbar}, {@code info-bar}, {@code highlight}, {@code status-bar},
 * {@code mono} (most are set for you by {@link Ui}).
 */
public final class Theme {

    private static final String CSS = """
            /* ============ Base ============ */
            .root {
                -fx-font-size: 13px;
                -fx-background-color: #f5f6fa;
                -fx-text-fill: #1f2937;
                -fx-accent: #4f46e5;
                -fx-focus-color: #6366f1;
                -fx-faint-focus-color: #6366f122;
            }
            .label {
                -fx-text-fill: #1f2937;
            }

            /* ============ Sidebar ============ */
            .sidebar {
                -fx-background-color: #111827;
                -fx-padding: 22 14 18 14;
                -fx-spacing: 4;
            }
            .brand-row {
                -fx-spacing: 10;
                -fx-alignment: center-left;
                -fx-padding: 0 4 18 4;
            }
            .brand-badge {
                -fx-background-color: linear-gradient(to bottom right, #6366f1, #8b5cf6);
                -fx-background-radius: 10;
                -fx-min-width: 38;
                -fx-min-height: 38;
                -fx-max-width: 38;
                -fx-max-height: 38;
                -fx-alignment: center;
            }
            .brand-badge-text {
                -fx-text-fill: white;
                -fx-font-size: 17px;
                -fx-font-weight: bold;
            }
            .sidebar .app-name {
                -fx-text-fill: white;
                -fx-font-size: 14px;
                -fx-font-weight: bold;
                -fx-wrap-text: true;
            }
            .sidebar .app-tagline {
                -fx-text-fill: #9ca3af;
                -fx-font-size: 11px;
            }
            .sidebar .nav-heading {
                -fx-text-fill: #6b7280;
                -fx-font-size: 10px;
                -fx-font-weight: bold;
                -fx-padding: 6 8 4 8;
            }
            .sidebar .toggle-button {
                -fx-background-color: transparent;
                -fx-text-fill: #d1d5db;
                -fx-alignment: center-left;
                -fx-graphic-text-gap: 12;
                -fx-padding: 10 12 10 12;
                -fx-background-radius: 8;
                -fx-background-insets: 0;
                -fx-font-size: 13.5px;
                -fx-cursor: hand;
            }
            .sidebar .toggle-button .nav-icon {
                -fx-text-fill: #9ca3af;
                -fx-font-size: 15px;
                -fx-min-width: 18;
                -fx-alignment: center;
            }
            .sidebar .toggle-button:hover {
                -fx-background-color: #1f2937;
                -fx-text-fill: white;
            }
            .sidebar .toggle-button:selected {
                -fx-background-color: #4f46e5;
                -fx-text-fill: white;
                -fx-font-weight: bold;
            }
            .sidebar .toggle-button:selected .nav-icon {
                -fx-text-fill: white;
            }
            .sidebar .user-chip {
                -fx-background-color: #1f2937;
                -fx-background-radius: 10;
                -fx-padding: 10;
                -fx-spacing: 10;
                -fx-alignment: center-left;
            }
            .sidebar .avatar {
                -fx-background-color: #4f46e5;
                -fx-background-radius: 20;
                -fx-min-width: 34;
                -fx-min-height: 34;
                -fx-max-width: 34;
                -fx-max-height: 34;
                -fx-alignment: center;
            }
            .sidebar .avatar-text {
                -fx-text-fill: white;
                -fx-font-weight: bold;
            }
            .sidebar .signed-in {
                -fx-text-fill: #f9fafb;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-wrap-text: true;
            }
            .sidebar .signed-in-role {
                -fx-text-fill: #9ca3af;
                -fx-font-size: 11px;
            }
            .sidebar .sign-out {
                -fx-background-color: transparent;
                -fx-border-color: #374151;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
                -fx-text-fill: #d1d5db;
                -fx-padding: 8 12 8 12;
                -fx-cursor: hand;
            }
            .sidebar .sign-out:hover {
                -fx-background-color: #1f2937;
                -fx-text-fill: white;
            }

            /* ============ Screens, cards, headings ============ */
            .screen {
                -fx-padding: 18 22 10 22;
                -fx-spacing: 12;
            }
            .screen-title {
                -fx-font-size: 24px;
                -fx-font-weight: bold;
                -fx-text-fill: #111827;
            }
            .screen-subtitle {
                -fx-text-fill: #6b7280;
                -fx-font-size: 13px;
            }
            .section {
                -fx-background-color: white;
                -fx-background-radius: 12;
                -fx-border-color: #e5e7eb;
                -fx-border-radius: 12;
                -fx-padding: 12 14 14 14;
                -fx-spacing: 8;
                -fx-effect: dropshadow(gaussian, rgba(17, 24, 39, 0.05), 10, 0, 0, 2);
            }
            .section-title {
                -fx-font-size: 15px;
                -fx-font-weight: bold;
                -fx-text-fill: #111827;
            }
            .toolbar {
                -fx-spacing: 8;
                -fx-alignment: center-left;
            }
            .info-bar {
                -fx-background-color: #eef2ff;
                -fx-background-radius: 10;
                -fx-border-color: #c7d2fe;
                -fx-border-radius: 10;
                -fx-padding: 10 14 10 14;
                -fx-spacing: 8;
            }
            .info-bar-title {
                -fx-font-weight: bold;
                -fx-text-fill: #3730a3;
            }
            .highlight {
                -fx-font-weight: bold;
                -fx-text-fill: #4f46e5;
            }
            .muted {
                -fx-text-fill: #6b7280;
            }
            .status-bar {
                -fx-background-color: #ecfdf5;
                -fx-text-fill: #065f46;
                -fx-border-color: #a7f3d0;
                -fx-border-radius: 10;
                -fx-background-radius: 10;
                -fx-padding: 8 14 8 14;
            }
            .form-label {
                -fx-font-weight: bold;
                -fx-text-fill: #374151;
            }
            .form-grid {
                -fx-padding: 8 6 8 6;
            }
            .placeholder-title {
                -fx-font-size: 24px;
                -fx-font-weight: bold;
                -fx-text-fill: #111827;
            }
            .placeholder-text {
                -fx-font-size: 14px;
                -fx-text-fill: #6b7280;
            }

            /* ============ Buttons ============ */
            .button {
                -fx-background-color: white;
                -fx-border-color: #d1d5db;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
                -fx-background-insets: 0;
                -fx-text-fill: #374151;
                -fx-font-weight: 600;
                -fx-padding: 7 14 7 14;
                -fx-cursor: hand;
            }
            .button:hover {
                -fx-background-color: #f3f4f6;
                -fx-border-color: #9ca3af;
            }
            .button:pressed {
                -fx-background-color: #e5e7eb;
            }
            .button:focused {
                -fx-border-color: #6366f1;
            }
            .button:disabled {
                -fx-opacity: 0.45;
            }
            .button.primary, .button:default {
                -fx-background-color: #4f46e5;
                -fx-border-color: #4f46e5;
                -fx-text-fill: white;
            }
            .button.primary:hover, .button:default:hover {
                -fx-background-color: #4338ca;
                -fx-border-color: #4338ca;
            }
            .button.primary:pressed, .button:default:pressed {
                -fx-background-color: #3730a3;
            }
            .button.danger {
                -fx-background-color: white;
                -fx-border-color: #fca5a5;
                -fx-text-fill: #b91c1c;
            }
            .button.danger:hover {
                -fx-background-color: #fef2f2;
                -fx-border-color: #ef4444;
            }
            .button.chip {
                -fx-background-color: #eef2ff;
                -fx-border-color: #c7d2fe;
                -fx-text-fill: #3730a3;
                -fx-background-radius: 20;
                -fx-border-radius: 20;
                -fx-padding: 4 12 4 12;
                -fx-font-size: 12px;
            }
            .button.chip:hover {
                -fx-background-color: #e0e7ff;
            }
            .separator:vertical .line {
                -fx-border-color: #e5e7eb;
                -fx-border-width: 0 0 0 1;
            }

            /* ============ Tables and lists ============ */
            .table-view {
                -fx-background-color: white;
                -fx-border-color: #e5e7eb;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
                -fx-background-insets: 0;
                -fx-padding: 0;
                -fx-table-cell-border-color: transparent;
            }
            .table-view .column-header-background {
                -fx-background-color: #f9fafb;
                -fx-background-radius: 8 8 0 0;
                -fx-border-color: transparent transparent #e5e7eb transparent;
            }
            .table-view .column-header, .table-view .filler {
                -fx-background-color: transparent;
                -fx-border-color: transparent;
                -fx-size: 34;
            }
            .table-view .column-header .label {
                -fx-text-fill: #4b5563;
                -fx-font-weight: bold;
                -fx-font-size: 12px;
                -fx-alignment: center-left;
                -fx-padding: 0 0 0 2;
            }
            .table-row-cell {
                -fx-background-color: white;
                -fx-border-color: transparent transparent #f3f4f6 transparent;
                -fx-cell-size: 32;
            }
            .table-row-cell:odd {
                -fx-background-color: #fcfcfd;
            }
            .table-row-cell:hover {
                -fx-background-color: #f5f3ff;
            }
            .table-row-cell:selected {
                -fx-background-color: #e0e7ff;
            }
            .table-row-cell:selected .table-cell {
                -fx-text-fill: #1e1b4b;
            }
            .table-cell {
                -fx-text-fill: #1f2937;
                -fx-alignment: center-left;
                -fx-padding: 0 5 0 5;
            }
            .list-view {
                -fx-background-color: white;
                -fx-border-color: #e5e7eb;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
                -fx-background-insets: 0;
                -fx-padding: 0;
            }
            .list-cell {
                -fx-background-color: white;
                -fx-text-fill: #1f2937;
                -fx-padding: 4 10 4 10;
            }
            .list-cell:odd {
                -fx-background-color: #fcfcfd;
            }
            .list-cell:filled:hover {
                -fx-background-color: #f5f3ff;
            }
            .list-cell:filled:selected {
                -fx-background-color: #e0e7ff;
                -fx-text-fill: #1e1b4b;
            }
            .placeholder .label {
                -fx-text-fill: #9ca3af;
            }

            /* ============ Inputs ============ */
            .text-field, .password-field, .text-area, .combo-box-base, .date-picker .text-field {
                -fx-background-color: white;
                -fx-border-color: #d1d5db;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
                -fx-background-insets: 0;
                -fx-padding: 7 10 7 10;
                -fx-prompt-text-fill: #9ca3af;
            }
            .text-area {
                -fx-padding: 0;
                -fx-min-height: 76;
            }
            .text-area .content {
                -fx-background-color: white;
                -fx-background-radius: 8;
            }
            .text-field:focused, .password-field:focused, .text-area:focused, .combo-box-base:focused {
                -fx-border-color: #6366f1;
                -fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.25), 6, 0, 0, 0);
            }
            .combo-box-base {
                -fx-padding: 0;
            }
            .combo-box .list-cell {
                -fx-background-color: transparent;
                -fx-padding: 7 10 7 10;
            }
            .combo-box-popup .list-view {
                -fx-effect: dropshadow(gaussian, rgba(17, 24, 39, 0.15), 12, 0, 0, 4);
            }
            .check-box .box, .radio-button .radio {
                -fx-background-color: white;
                -fx-border-color: #9ca3af;
            }
            .check-box:selected .box {
                -fx-background-color: #4f46e5;
                -fx-border-color: #4f46e5;
            }
            .check-box:selected .mark {
                -fx-background-color: white;
            }
            .progress-bar > .track {
                -fx-background-color: #e5e7eb;
                -fx-background-radius: 6;
            }
            .progress-bar > .bar {
                -fx-background-color: #4f46e5;
                -fx-background-radius: 6;
                -fx-background-insets: 0;
                -fx-padding: 4;
            }

            /* ============ Tabs (admin) ============ */
            .tab-pane > .tab-header-area {
                -fx-padding: 0 0 8 0;
            }
            .tab-pane > .tab-header-area > .tab-header-background {
                -fx-background-color: transparent;
                -fx-border-color: transparent transparent #e5e7eb transparent;
            }
            .tab-pane .tab {
                -fx-background-color: transparent;
                -fx-background-insets: 0;
                -fx-padding: 6 6 6 6;
                -fx-cursor: hand;
            }
            .tab-pane .tab .tab-label {
                -fx-text-fill: #6b7280;
                -fx-font-weight: 600;
                -fx-font-size: 13px;
            }
            .tab-pane .tab:hover .tab-label {
                -fx-text-fill: #111827;
            }
            .tab-pane .tab:selected {
                -fx-border-color: transparent transparent #4f46e5 transparent;
                -fx-border-width: 0 0 3 0;
            }
            .tab-pane .tab:selected .tab-label {
                -fx-text-fill: #4f46e5;
            }
            .tab-pane > .tab-content-area {
                -fx-background-color: transparent;
            }
            .tab-pane:focused > .tab-header-area > .headers-region > .tab:selected .focus-indicator {
                -fx-border-color: transparent;
            }

            /* ============ Split panes, scrollbars, dialogs ============ */
            .split-pane {
                -fx-background-color: transparent;
                -fx-padding: 0;
            }
            .split-pane > .split-pane-divider {
                -fx-background-color: transparent;
                -fx-padding: 0 3 0 3;
            }
            .scroll-pane, .scroll-pane > .viewport {
                -fx-background-color: transparent;
            }
            .scroll-bar {
                -fx-background-color: transparent;
            }
            .scroll-bar .track {
                -fx-background-color: transparent;
                -fx-border-color: transparent;
            }
            .scroll-bar .thumb {
                -fx-background-color: #d1d5db;
                -fx-background-radius: 6;
            }
            .scroll-bar .thumb:hover {
                -fx-background-color: #9ca3af;
            }
            .scroll-bar .increment-button, .scroll-bar .decrement-button {
                -fx-padding: 0;
                -fx-background-color: transparent;
            }
            .scroll-bar .increment-arrow, .scroll-bar .decrement-arrow {
                -fx-padding: 0;
                -fx-shape: " ";
            }
            .dialog-pane {
                -fx-background-color: white;
            }
            .dialog-pane > .button-bar > .container {
                -fx-padding: 8 16 12 16;
            }
            .dialog-pane > .content.label {
                -fx-padding: 8 16 8 16;
            }
            .tooltip {
                -fx-background-color: #111827;
                -fx-text-fill: white;
                -fx-background-radius: 6;
            }

            /* ============ Notification feed ============ */
            .feed-box {
                -fx-background-color: transparent;
                -fx-padding: 0 22 14 22;
                -fx-spacing: 6;
            }
            .feed-box > .title {
                -fx-background-color: white;
                -fx-background-radius: 10;
                -fx-border-color: #e5e7eb;
                -fx-border-radius: 10;
            }
            .feed-box > .title > .text {
                -fx-font-weight: bold;
                -fx-text-fill: #374151;
            }
            .feed-box > .content {
                -fx-background-color: transparent;
                -fx-border-color: transparent;
                -fx-padding: 6 0 0 0;
            }
            .feed-title {
                -fx-font-weight: bold;
                -fx-text-fill: #374151;
            }
            .feed .list-cell, .mono {
                -fx-font-family: "Menlo", "Monospaced";
                -fx-font-size: 12px;
            }

            /* ============ Dashboard cards ============ */
            .stat-card {
                -fx-background-color: white;
                -fx-background-radius: 12;
                -fx-border-color: #e5e7eb;
                -fx-border-radius: 12;
                -fx-padding: 16 18 16 18;
                -fx-spacing: 4;
                -fx-min-width: 210;
                -fx-effect: dropshadow(gaussian, rgba(17, 24, 39, 0.05), 10, 0, 0, 2);
            }
            .stat-card .stat-dot {
                -fx-background-radius: 6;
                -fx-min-width: 28;
                -fx-min-height: 6;
                -fx-max-width: 28;
                -fx-max-height: 6;
            }
            .stat-card.accent-0 .stat-dot { -fx-background-color: #6366f1; }
            .stat-card.accent-1 .stat-dot { -fx-background-color: #10b981; }
            .stat-card.accent-2 .stat-dot { -fx-background-color: #f59e0b; }
            .stat-card.accent-3 .stat-dot { -fx-background-color: #ec4899; }
            .stat-value {
                -fx-font-size: 28px;
                -fx-font-weight: bold;
                -fx-text-fill: #111827;
            }
            .stat-label {
                -fx-text-fill: #6b7280;
            }

            /* ============ Login ============ */
            .login-root {
                -fx-background-color: #f5f6fa;
            }
            .login-brand {
                -fx-background-color: linear-gradient(to bottom right, #312e81, #4f46e5 60%, #7c3aed);
                -fx-padding: 48;
                -fx-spacing: 14;
                -fx-alignment: center-left;
            }
            .login-brand-title {
                -fx-text-fill: white;
                -fx-font-size: 32px;
                -fx-font-weight: bold;
                -fx-wrap-text: true;
            }
            .login-brand-text {
                -fx-text-fill: #c7d2fe;
                -fx-font-size: 15px;
                -fx-wrap-text: true;
            }
            .login-brand-point {
                -fx-text-fill: white;
                -fx-font-size: 14px;
            }
            .login-card {
                -fx-background-color: white;
                -fx-background-radius: 16;
                -fx-border-color: #e5e7eb;
                -fx-border-radius: 16;
                -fx-padding: 34 36 30 36;
                -fx-spacing: 12;
                -fx-max-width: 400;
                -fx-effect: dropshadow(gaussian, rgba(17, 24, 39, 0.10), 24, 0, 0, 8);
            }
            .login-card .screen-title {
                -fx-font-size: 22px;
            }
            .login-error {
                -fx-text-fill: #b91c1c;
            }
            """;

    /** The stylesheet as a URL JavaFX can load. */
    public static final String URL = "data:text/css;base64,"
            + Base64.getEncoder().encodeToString(CSS.getBytes(StandardCharsets.UTF_8));

    private Theme() {
    }

    public static void apply(Scene scene) {
        if (!scene.getStylesheets().contains(URL)) {
            scene.getStylesheets().add(URL);
        }
    }

    /** For dialogs, which have their own scene. */
    public static void apply(Parent parent) {
        if (!parent.getStylesheets().contains(URL)) {
            parent.getStylesheets().add(URL);
        }
    }
}
