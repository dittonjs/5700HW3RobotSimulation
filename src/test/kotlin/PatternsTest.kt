import command.CommandInvoker
import command.RobotActuator
import command.SetTrackVelocitiesCommand
import environment.AbstractEnvironment
import environment.Obstacle
import geometry.Pose
import geometry.Rectangle
import model.Robot
import observer.Observer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class Bare : AbstractEnvironment() {
    override val name = "bare"
    override val bounds = Rectangle(0.0, 0.0, 2000.0, 2000.0)
    override val obstacles = emptyList<Obstacle>()
    override fun startPose() = Pose(100.0, 100.0, 0.0)
}

class PatternsTest {

    @Test
    fun `invoker undo and redo restore track velocities`() {
        val robot = Robot(Pose(100.0, 100.0, 0.0))
        val invoker = CommandInvoker()
        val actuator: RobotActuator = robot

        invoker.run(SetTrackVelocitiesCommand(actuator, 50.0, 50.0))
        invoker.run(SetTrackVelocitiesCommand(actuator, -30.0, 30.0))
        assertEquals(-30.0, robot.leftTrackVelocity)
        assertEquals(30.0, robot.rightTrackVelocity)

        invoker.undo() // back to (50, 50)
        assertEquals(50.0, robot.leftTrackVelocity)
        assertEquals(50.0, robot.rightTrackVelocity)

        invoker.undo() // back to (0, 0)
        assertEquals(0.0, robot.leftTrackVelocity)

        invoker.redo() // forward to (50, 50)
        assertEquals(50.0, robot.leftTrackVelocity)
    }

    @Test
    fun `observer receives sensor updates as the robot moves`() {
        val robot = Robot(Pose(100.0, 100.0, 0.0))
        val env = Bare()
        var updates = 0
        var lastTemp = Double.NaN
        robot.temperature.subscribe(Observer { v -> updates++; lastTemp = v })

        robot.updateSensors(env)  // first reading → one notification
        assertTrue(updates >= 1, "updates=$updates")
        assertEquals(20.0, lastTemp) // ambient default for a world with no field
    }
}
