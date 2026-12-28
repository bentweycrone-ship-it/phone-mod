package com.foldphone;

import net.minecraft.client.gui.GuiGraphics;

/** Our own 12x12 pixel art. A tile colour of 0 means no tile behind the picture. */
enum Icon {
    CAMERA(0xFF8A8F9C, "............", "............", "...KKKK.....", ".KKKKKKKKKK.", ".KKKSSSSKKY.", ".KKSBBBBSKK.",
            ".KKSBCBBSKK.", ".KKSBBBBSKK.", ".KKKSSSSKKK.", ".KKKKKKKKKK.", "............", "............"),
    PHOTOS(0xFF9A6BD6, "............", ".WWWWWWWWWW.", ".WCCCCCCCCW.", ".WCYYCCCCCW.", ".WCYYCCCCCW.", ".WCCCCCGCCW.",
            ".WCCGCGGGCW.", ".WCGGGGGGGW.", ".WGGGGGGGGW.", ".WWWWWWWWWW.", "............", "............"),
    MUSIC(0xFFE0456B, "............", "....WWWWWWW.", "....WWWWWWW.", "....W.....W.", "....W.....W.", "....W.....W.",
            "....W.....W.", "..WWW...WWW.", ".WWWW..WWWW.", "..WW....WW..", "............", "............"),
    MAP(0xFFEDE6D6, "............", ".GGGGTTBBBB.", ".GGGGTTBBBB.", ".GGGTTBBBBB.", ".GGGTTRRBBB.", ".TTTTTRRTTT.",
            ".TTTTRTTTTT.", ".GGGTTGGGGG.", ".GGGTTGGDGG.", ".GGTTGGDDDG.", "............", "............"),
    CLOCK(0xFF2A2D38, "............", "....WWWW....", "..WWWWWWWW..", "..WWWKWWWW..", ".WWWWKWWWWW.", ".WWWWKWWWWW.",
            ".WWWWKKKWWW.", ".WWWWWWWWWW.", "..WWWWWWWW..", "..WWWWWWWW..", "....WWWW....", "............"),
    CALENDAR(0xFFF4F4F7, "............", ".RRRRRRRRRR.", ".RRRRRRRRRR.", "............", ".....KK.....", "....KKK.....",
            ".....KK.....", ".....KK.....", ".....KK.....", "...KKKKKK...", "............", "............"),
    WEATHER(0xFF3D8BE0, "............", "..YYY.......", ".YYYYY......", ".YYYYYWWW...", ".YYYWWWWWW..", "..YWWWWWWWW.",
            ".WWWWWWWWWW.", ".WWWWWWWWWW.", "..WWWWWWWW..", "...C..C..C..", "..C..C..C...", "............"),
    COMPASS(0xFF2A2D38, "............", "....LLLL....", "..LLWRRWLL..", "..LWWRRWWL..", ".LWWWRRWWWL.", ".LWWWKKWWWL.",
            ".LWWWSSWWWL.", ".LWWWSSWWWL.", "..LWWSSWWL..", "..LLWSSWLL..", "....LLLL....", "............"),
    CALC(0xFFF2922E, "............", "..KKKKKKKK..", "..KCCCCCCK..", "..KCCCCCCK..", "..KKKKKKKK..", "..KWKWKOKK..",
            "..KKKKKKKK..", "..KWKWKOKK..", "..KKKKKKKK..", "..KWKWKOKK..", "..KKKKKKKK..", "............"),
    SETTINGS(0xFF5C616E, "............", ".....LL.....", "..L.LLLL.L..", "..LLLLLLLL..", "...LL..LL...", ".LLL....LLL.",
            ".LLL....LLL.", "...LL..LL...", "..LLLLLLLL..", "..L.LLLL.L..", ".....LL.....", "............"),
    CARDS(0xFF1F7A45, "............", ".WWWWWW.....", ".WKWWWW.....", ".WWWWWWWWWW.", ".WWWWWWWWWW.", ".WWWWWWRWRW.",
            ".WWWWWRRRRR.", ".WWWWWRRRRR.", ".WWWWWWRRRW.", ".....WWWRWW.", ".....WWWWWW.", "............"),
    SNAKE(0xFFA8D468, "............", ".DDDDDDDD...", ".DDDDDDDD...", "......DDD...", "......DDD...", "..DDDDDDD...",
            "..DDDDDDD...", "..DDD.......", "..DDD....RR.", "..DDDKDD.RR.", "..DDDDDD....", "............"),
    TILES(0xFFEDC56B, "............", ".WWWWW.OOOO.", ".WWWWW.OOOO.", ".WWWWW.OOOO.", ".WWWWW.OOOO.", "............",
            ".OOOOO.RRRR.", ".OOOOO.RRRR.", ".OOOOO.RRRR.", ".OOOOO.RRRR.", "............", "............"),
    MINE(0xFFBFC3CC, "............", ".....KK.....", "..K..KK..K..", "...KKKKKK...", "...KWKKKK...", ".KKKWWKKKKK.",
            ".KKKKKKKKKK.", "...KKKKKK...", "...KKKKKK...", "..K..KK..K..", ".....KK.....", "............"),
    TICTAC(0xFF7B4FBF, "............", "...W...W....", "R.RW...W....", ".R.W...W....", "R.RW...W....", "WWWWWWWWWWWW",
            "...W.YYW....", "...WY..Y....", "...W.YYW....", "WWWWWWWWWWWW", "...W...WR.R.", "...W...W.R.."),
    PONG(0xFF23252F, "............", ".WWWW.......", "............", "............", "........WW..", "........WW..",
            "............", "......S.....", "....S.......", "............", "......WWWW..", "............"),
    MEMORY(0xFF3A56B0, "............", ".WWWW.OOOO..", ".WRRW.OOOO..", ".WRRW.OOOO..", ".WWWW.OOOO..", "............",
            ".OOOO.WWWW..", ".OOOO.WRRW..", ".OOOO.WRRW..", ".OOOO.WWWW..", "............", "............"),
    ELYTRA(0xFF7CC4F2, "............", "....PPPP....", ".PPPP..PPPP.", ".PPPPKKPPPP.", ".PPPPKKPPPP.", ".PPP.KK.PPP.",
            "..PP.KK.PP..", "..P..KK..P..", ".....KK.....", "............", "............", "............"),
    HOME(0, "............", ".....WW.....", "....WWWW....", "...WWWWWW...", "..WWWWWWWW..", ".WWWWWWWWWW.",
            "..WWWWWWWW..", "..WWW..WWW..", "..WWW..WWW..", "..WWW..WWW..", "............", "............"),
    BACK(0, "............", ".......WW...", "......WW....", ".....WW.....", "....WW......", "...WW.......",
            "...WW.......", "....WW......", ".....WW.....", "......WW....", ".......WW...", "............"),
    SPLIT(0, "............", "............", ".WWWW..WWWW.", ".WWWW..WWWW.", ".WWWW..WWWW.", ".WWWW..WWWW.",
            ".WWWW..WWWW.", ".WWWW..WWWW.", ".WWWW..WWWW.", ".WWWW..WWWW.", "............", "............"),
    SEARCH(0, "............", "...WWWW.....", "..W....W....", ".W......W...", ".W......W...", ".W......W...",
            "..W....W....", "...WWWWW....", ".......WW...", "........WW..", ".........W..", "............"),
    WIFI(0, "............", "............", "...WWWWWW...", "..W......W..", ".W..WWWW..W.", "...W....W...",
            "....WWWW....", "...W....W...", ".....WW.....", ".....WW.....", "............", "............");

    private final int tile;
    private final String[] art;

    Icon(int tile, String... art) {
        this.tile = tile;
        this.art = art;
    }

    private static int color(char c) {
        return switch (c) {
            case 'K' -> 0xFF20222A;
            case 'R' -> 0xFFE0453A;
            case 'G' -> 0xFF4CB050;
            case 'D' -> 0xFF2E6B32;
            case 'B' -> 0xFF3D7BE0;
            case 'C' -> 0xFF6FD3F0;
            case 'Y' -> 0xFFFFD84A;
            case 'O' -> 0xFFF2922E;
            case 'P' -> 0xFF8A56C9;
            case 'S' -> 0xFF8B8F9A;
            case 'L' -> 0xFFCDD1DA;
            case 'T' -> 0xFFE8CFA0;
            default -> 0xFFFFFFFF;
        };
    }

    void draw(GuiGraphics g, int left, int top, int size) {
        int grid = tile == 0 ? 12 : 16;
        int offset = tile == 0 ? 0 : 2;
        g.pose().pushMatrix();
        g.pose().translate(left, top);
        g.pose().scale(size / (float) grid, size / (float) grid);
        if (tile != 0) {
            Draw.round(g, 0, 0, 16, 16, 3, 0xFF1C1D25);
            Draw.round(g, 1, 1, 14, 14, 2, tile);
            g.fill(3, 1, 13, 2, 0x66FFFFFF);
            g.fill(3, 14, 13, 15, 0x44000000);
        }
        for (int row = 0; row < art.length; row++) {
            for (int col = 0; col < art[row].length(); col++) {
                char c = art[row].charAt(col);
                if (c != '.') g.fill(offset + col, offset + row, offset + col + 1, offset + row + 1, color(c));
            }
        }
        g.pose().popMatrix();
    }
}
