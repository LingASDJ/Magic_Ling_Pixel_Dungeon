/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

public class AuraParticle extends PixelParticle.Shrinking {

    public static final Emitter.Factory FACTORY = new Emitter.Factory() {
        @Override
        public void emit( Emitter emitter, int index, float x, float y ) {
            ((AuraParticle)emitter.recycle( AuraParticle.class )).reset( x, y );
        }
        @Override
        public boolean lightMode() {
            return true;
        }
    };

    public AuraParticle() {
        super();

        lifespan = 0.8f;

        // 死灵光环使用偏冷的深蓝色，避免纯青色在暗色地牢里过于刺眼
        color( 0x3AA0FF );
    }

    public void reset( float x, float y){
        revive();

        this.x = x;
        this.y = y;

        left = lifespan;
        size = 6;

        speed.set( Random.Float( -5, +5 ), Random.Float( -10, -22 ) );
    }

    @Override
    public void update() {
        super.update();

        // 随寿命渐隐，而不是原实现的渐显后突然消失
        am = left / lifespan;
    }

}
