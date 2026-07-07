package programs

import api.RobotApi
import api.RobotProgram
import command.SetTrackVelocitiesCommand
import javafx.scene.paint.Color
import observer.Observer
import kotlin.random.Random

/**
 * EXAMPLE program (reference solution). Subscribes to the sonar and vision sensors: turns away from
 * walls the sonar detects, and charges the ball whenever vision sees red ahead. A little randomness
 * keeps it from looping. Finding the ball is exactly the challenge students are asked to solve, so
 * this naive wanderer is not guaranteed to succeed from every start.
 */
class BallFinderProgram : RobotProgram {
    override val name = "Ball Finder (wander + home)"

    private val cruise = 100.0
    private val pivot = 85.0
    private val tooClose = 60.0
    private val rng = Random.Default

    private var sonar = Double.MAX_VALUE
    private var seesBall = false
    private var avoidDir = 0.0
    private var api: RobotApi? = null

    private val onSonar = Observer<Double> { sonar = it; recompute() }
    private val onVision = Observer<Color> { seesBall = isRed(it); recompute() }

    override fun startProgram(robot: RobotApi) {
        api = robot
        avoidDir = 0.0
        robot.sensors.sonar.subscribe(onSonar)
        robot.sensors.vision.subscribe(onVision)
        recompute()
    }

    override fun stopProgram(robot: RobotApi) {
        robot.sensors.sonar.unsubscribe(onSonar)
        robot.sensors.vision.unsubscribe(onVision)
        robot.perform(SetTrackVelocitiesCommand(robot.actuator, 0.0, 0.0))
        api = null
    }

    private fun isRed(c: Color) = c.red > 0.6 && c.green < 0.4 && c.blue < 0.4

    private fun recompute() {
        val robot = api ?: return
        val (lv, rv) = when {
            seesBall -> { avoidDir = 0.0; cruise to cruise }               // ball ahead → charge
            sonar < tooClose -> {                                          // wall ahead → turn until clear
                if (avoidDir == 0.0) avoidDir = if (rng.nextBoolean()) 1.0 else -1.0
                if (avoidDir > 0) pivot to -pivot else -pivot to pivot
            }
            else -> { avoidDir = 0.0; cruise to cruise }                   // clear → explore forward
        }
        robot.perform(SetTrackVelocitiesCommand(robot.actuator, lv, rv))
    }
}
