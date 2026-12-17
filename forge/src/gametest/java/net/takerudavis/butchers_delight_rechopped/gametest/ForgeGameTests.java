package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.gametest.GameTestHolder;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@GameTestHolder(ButchersConstants.MODID)
public class ForgeGameTests {

    private static final List<Class<?>> TESTS = List.of(
            CarcassTests.class,
            RoasterTests.class,
            TanningRackTests.class,
            SavedDataTests.class,
            LightTests.class
    );

    @GameTestGenerator
    public static List<TestFunction> commonTests() {
        List<TestFunction> tests = new ArrayList<>();
        for (Class<?> holder : TESTS) {
            for (Method method : holder.getDeclaredMethods()) {
                GameTest test = method.getAnnotation(GameTest.class);
                if (test == null) continue;
                tests.add(new TestFunction(test.batch(), holder.getSimpleName() + "." + method.getName(), test.template(),
                        Rotation.NONE, test.timeoutTicks(), test.setupTicks(), test.required(),
                        test.requiredSuccesses(), test.attempts(), helper -> run(method, helper)));
            }
        }
        return tests;
    }

    private static void run(Method method, GameTestHelper helper) {
        try {
            method.invoke(null, helper);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException cause) throw cause;
            throw new RuntimeException(e.getCause());
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}