package programs

import api.RobotApi
import api.RobotProgram
import command.SetTrackVelocitiesCommand
import observer.Observer
import kotlin.random.Random

/**
 * EXAMPLE program (reference solution). Subscribes to the temperature sensor and does "run and
 * tumble" gradient ascent: drive straight while it keeps getting warmer; when it stops improving,
 * pivot to a new heading and try again. The temperature notifications are the program's clock.
 */
class HotSpotSeekerProgram : RobotProgram {
    override val name = "Hot Spot Seeker"

    private val cruise = 85.0
    private val pivot = 70.0
    private val rng = Random.Default

    private var lastTemp = Double.NEGATIVE_INFINITY
    private var tumbleTicks = 0
    private var tumbleDir = 1.0
    private var api: RobotApi? = null

    private val onTemperature = Observer<Double> { temp -> react(temp) }

    override fun startProgram(robot: RobotApi) {
        api = robot
        lastTemp = Double.NEGATIVE_INFINITY
        tumbleTicks = 0
        robot.sensors.temperature.subscribe(onTemperature)
    }

    override fun stopProgram(robot: RobotApi) {
        robot.sensors.temperature.unsubscribe(onTemperature)
        robot.perform(SetTrackVelocitiesCommand(robot.actuator, 0.0, 0.0))
        api = null
    }

    private fun react(temp: Double) {
        val robot = api ?: return
        val (lv, rv) = if (tumbleTicks > 0) {
            tumbleTicks--
            if (tumbleDir > 0) pivot to -pivot else -pivot to pivot
        } else {
            if (temp <= lastTemp + 0.05) {
                // not getting warmer (cooled off, or stuck against a wall) → reorient, then run again
                tumbleTicks = 8 + rng.nextInt(22)
                tumbleDir = if (rng.nextBoolean()) 1.0 else -1.0
            }
            lastTemp = temp
            cruise to cruise
        }
        robot.perform(SetTrackVelocitiesCommand(robot.actuator, lv, rv))
    }
}
