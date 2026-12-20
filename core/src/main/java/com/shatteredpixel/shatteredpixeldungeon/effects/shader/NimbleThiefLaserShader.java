package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 古墓当铺四柱能量/激光束的着色器。
 *
 * <p>画面完全由 shader 生成：中间是白蓝色高亮核心，两侧是青蓝色柔光；
 * 能量光团沿着光束方向不断向汇聚点流动。{@code uTime} 控制流动动画，
 * {@code uSeed} 让四根柱子的光束具有不同相位。</p>
 */
public class NimbleThiefLaserShader extends ShaderScript {

    private final Uniform uTime;
    private final Uniform uSeed;

    public NimbleThiefLaserShader() {
        super();

        uTime = customUniform( "uTime" );
        uSeed = customUniform( "uSeed" );
    }

    public static NimbleThiefLaserShader get() {
        return Script.use( NimbleThiefLaserShader.class );
    }

    public void setTime( float time ) {
        uTime.value1f( time );
    }

    public void setSeed( float seed ) {
        uSeed.value1f( seed );
    }

    @Override
    protected String effectSource() {
        return loadEffect( SHADER_PATH );
    }

    private static final String SHADER_PATH = "shaders/nimble_thief_laser.glsl";
}
