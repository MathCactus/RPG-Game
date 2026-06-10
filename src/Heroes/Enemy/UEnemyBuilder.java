/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy;

import CoreUtils.FVector2;
import CoreUtils.UMasterFunctionLibrary;
import GraFX.USpriteSheet;
import Heroes.Enemy.Boss.ABoss;
import Heroes.Enemy.Ranged.ARangedEnemy;
import Heroes.Enemy.specialEnemy.AWizard;

/**
 * Generates enemies with the builder pattern
 */
public final class UEnemyBuilder {
    private static final USpriteSheet NormalEnemySheet;
    private static final USpriteSheet RangedEnemySheet;
    private static final USpriteSheet WizardSheet;
    private static final USpriteSheet sheet;

    static {
        NormalEnemySheet = new USpriteSheet("/Sprite/character/EnemySheet.png", 78, 49, false);
        RangedEnemySheet = new USpriteSheet("/Sprite/character/RangedEnemy.png", 62, 61, false);
        WizardSheet      = new USpriteSheet("/Sprite/character/specialEnemy.png", 250, 250, false);
        sheet            = new USpriteSheet("/Boss/Boss.png", 38, 38, true);
    }

    /**
     * Generate a normal enemy
     *
     * @return the reference to the newly generated enemy. If the result is omitted the object will be destroyed by the GC
     */
    public static ANormalEnemy GenerateNormalEnemy(FVector2 SpawnPosition,
                                                   float EnemyLevel) {

        ANormalEnemy[] enemies = new ANormalEnemy[]{
                new ANormalEnemy(NormalEnemySheet, SpawnPosition, 128, EnemyLevel),
                new ARangedEnemy(RangedEnemySheet, SpawnPosition, 128, EnemyLevel),
                new AWizard(WizardSheet, SpawnPosition, 128, EnemyLevel)
        };
        return enemies[UMasterFunctionLibrary.RandInt(0, enemies.length)];
        //        return enemies[1];
    }

    /**
     * Generate the boss
     *
     * @return the reference to the newly generated enemy. If the result is omitted the object will be destroyed by the GC
     */
    public static ANormalEnemy GenerateBoss1(FVector2 SpawnPosition) {

        return new ABoss(sheet, SpawnPosition, 100, 100);
    }
}
