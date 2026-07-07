package programs

import api.RobotApi
import api.RobotProgram
import command.SetTrackVelocitiesCommand
import observer.Observer

/**
 * EXAMPLE program (reference solution). Subscribes to the three line sensors and steers toward
 * whichever outer sensor still sees the line; if the line is lost (e.g. at a sharp corner) it
 * pivots toward the side it last saw it. Shows the program acting purely as an Observer of sensors.
 */
class LineFollowerProgram : RobotProgram {
    override val name = "Line Follower"

    private val cruise = 70.0
    private val steer = 22.0
    private val pivot = 46.0

    private var left = false
    private var center = false
    private var right = false
    private var lastSeenSide = 1.0
    private var api: RobotApi? = null

    private val onLeft = Observer<Boolean> { left = it; recompute() }
    private val onCenter = Observer<Boolean> { center = it; recompute() }
    private val onRight = Observer<Boolean> { right = it; recompute() }

    override fun startProgram(robot: RobotApi) {
        api = robot
        left = robot.sensors.lineLeft.reading ?: false
        center = robot.sensors.lineCenter.reading ?: false
        right = robot.sensors.lineRight.reading ?: false
        robot.sensors.lineLeft.subscribe(onLeft)
        robot.sensors.lineCenter.subscribe(onCenter)
        robot.sensors.lineRight.subscribe(onRight)
        recompute()
    }

    override fun stopProgram(robot: RobotApi) {
        robot.sensors.lineLeft.unsubscribe(onLeft)
        robot.sensors.lineCenter.unsubscribe(onCenter)
        robot.sensors.lineRight.unsubscribe(onRight)
        robot.perform(SetTrackVelocitiesCommand(robot.actuator, 0.0, 0.0))
        api = null
    }

    private fun recompute() {
        val robot = api ?: return
        val (lv, rv) = when {
            left && !right -> { lastSeenSide = 1.0; cruise to steer }   // line to the left → curve left
            right && !left -> { lastSeenSide = -1.0; steer to cruise }  // line to the right → curve right
            center -> cruise to cruise                                  // centered → straight
            else -> if (lastSeenSide > 0) pivot to -pivot else -pivot to pivot // lost → pivot to reacquire
        }
        robot.perform(SetTrackVelocitiesCommand(robot.actuator, lv, rv))
    }
}
