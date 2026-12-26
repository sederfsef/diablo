package diadlo.utils.other;

public class KeyUtil {
    public static String getKey(int key) {
        if (key == -1) {
            return "null";
        } else if ((key < 65 || key > 90) && (key < 48 || key > 57)) {
            if (key >= 290 && key <= 314) {
                return "F" + (key - 290 + 1);
            } else if (key >= 320 && key <= 329) {
                return "NUM" + (key - 320);
            } else {
                return switch (key) {
                    case 32 -> "SPACE";
                    case 39 -> "'";
                    case 44 -> ",";
                    case 45 -> "-";
                    case 46 -> ".";
                    case 47 -> "/";
                    case 59 -> ";";
                    case 61 -> "=";
                    case 91 -> "[";
                    case 92 -> "\\";
                    case 93 -> "]";
                    case 96 -> "`";
                    case 256 -> "ESC";
                    case 257 -> "ENTER";
                    case 258 -> "TAB";
                    case 259 -> "BACK";
                    case 260 -> "INS";
                    case 261 -> "DEL";
                    case 262 -> "RIGHT";
                    case 263 -> "LEFT";
                    case 264 -> "DOWN";
                    case 265 -> "UP";
                    case 266 -> "PGUP";
                    case 267 -> "PGDN";
                    case 268 -> "HOME";
                    case 269 -> "END";
                    case 280 -> "CAPS";
                    case 281 -> "SCRL";
                    case 282 -> "NUMLK";
                    case 283 -> "PRINT";
                    case 284 -> "PAUSE";
                    case 330 -> "NUM.";
                    case 331 -> "NUM/";
                    case 332 -> "NUM*";
                    case 333 -> "NUM-";
                    case 334 -> "NUM+";
                    case 335 -> "ENTER";
                    case 336 -> "NUM=";
                    case 340 -> "LSHIFT";
                    case 341 -> "LCTRL";
                    case 342 -> "LALT";
                    case 343 -> "LWIN";
                    case 344 -> "RSHIFT";
                    case 345 -> "RCTRL";
                    case 346 -> "RALT";
                    case 347 -> "RWIN";
                    case 348 -> "MENU";
                    default -> "KEY_" + key;
                };
            }
        } else {
            return String.valueOf((char) key);
        }
    }
}
