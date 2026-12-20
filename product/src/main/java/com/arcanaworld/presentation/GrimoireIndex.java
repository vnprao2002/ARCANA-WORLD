package com.arcanaworld.presentation;

/** Geometry shared by the readable two-page grimoire and the narrow contents view. */
public record GrimoireIndex(int columns,int rows,int pageSize,int pages) {
    public static final int STEP=19;
    private static final int PADDING=4;

    public static boolean spread(int width,int bodyHeight,int entries){
        return width>=354 && Math.max(0,bodyHeight-PADDING)/STEP*2>=entries;
    }
    public static GrimoireIndex fit(int width,int bodyHeight,int entries,boolean spread){
        if(entries<1)throw new IllegalArgumentException("Grimoire requires at least one chapter");
        int columns=spread?2:width>=228?3:width>=118?2:1;
        int rows=Math.max(1,(bodyHeight-PADDING)/STEP);
        int capacity=columns*rows;
        return new GrimoireIndex(columns,rows,capacity,(entries+capacity-1)/capacity);
    }
    public int pageFor(int index){return index/pageSize;}
    public int start(int page){return page*pageSize;}
}
