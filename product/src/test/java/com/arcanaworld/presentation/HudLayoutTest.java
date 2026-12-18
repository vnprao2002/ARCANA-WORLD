package com.arcanaworld.presentation;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.arcanaworld.presentation.HudLayout.Box;

class HudLayoutTest {
    @Test void leftOfHotbarAndOffhand(){
        var layout=HudLayout.fit(640,360,true);
        assertEquals(21,layout.slot());
        assertTrue(layout.strip().right()<320-91-30);
        assertEquals(layout.y()+layout.slot()+2,layout.manaY());
        assertEquals(320,layout.cast().x()+layout.cast().width()/2);
    }
    @Test void smallScaleReservesVanillaAndCrosshair(){
        var layout=HudLayout.fit(214,120,true);
        assertTrue(layout.strip().present());
        assertTrue(layout.strip().bottom()<=52);
        assertFalse(layout.strip().overlaps(layout.cast()));
    }
    @Test void chatSidebarAndVanillaWin(){
        var chat=new Box(0,116,280,84);var sidebar=new Box(416,55,96,125);
        var layout=HudLayout.fit(512,240,true,false,68,List.of(chat,sidebar));
        assertTrue(layout.strip().present());
        for(var box:List.of(layout.strip(),layout.cast(),layout.feedback())){
            assertFalse(box.overlaps(chat));assertFalse(box.overlaps(sidebar));
        }
    }
    @Test void dimensionsNeverOverlap(){
        for(int w=116;w<=960;w+=13)for(int h=102;h<=540;h+=9){
            var l=HudLayout.fit(w,h,true);
            assertFalse(l.strip().overlaps(l.cast()));assertFalse(l.feedback().overlaps(l.cast()));
            for(var b:List.of(l.strip(),l.cast(),l.feedback()))if(b.present()){
                assertTrue(b.x()>=3&&b.y()>=3&&b.right()<=w-3&&b.bottom()<=h-3);
                assertFalse(b.overlaps(new Box(w/2-12,h/2-12,24,24)));
            }
        }
    }
}
