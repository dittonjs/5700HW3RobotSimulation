import api.DefaultRobotApi
import api.RobotApi
import api.RobotProgram
import command.CommandInvoker
import command.SetTrackVelocitiesCommand
import environment.AbstractEnvironment
import environment.Ball
import environment.Obstacle
import geometry.Pose
import geometry.Rectangle
import geometry.Vector2
import javafx.scene.paint.Color
import observer.Observer
import sim.ProgramRunner
import sim.Simulation
import kotlin.test.Test
import kotlin.test.assertTrue

/** Open world with a ball straight ahead of the robot start. */
private class BallAheadWorld : AbstractEnvironment() {
    override val name = "ball-ahead"
    override val bounds = Rectangle(0.0, 0.0, 1000.0, 600.0)
    override val obstacles = emptyList<Obstacle>()
    override val ball = Ball(Vector2(400.0, 300.0), 18.0, Color.RED)
    override fun startPose() = Pose(100.0, 300.0, 0.0) // facing +x, toward the ball
    override fun objectiveStatus(robotPos: Vector2, robotRadius: Double): String {
        val gap = robotPos.distanceTo(ball.center) - robotRadius - ball.radius
        return if (gap <= 0) "Ball reached!" else "gap ${gap.toInt()}"
    }
}

class IntegrationTest {

    @Test
    fun `a program that subscribes to a sensor and drives reaches the objective`() {
        val simulation = Simulation(BallAheadWorld())
        val invoker = CommandInvoker()
        val api = DefaultRobotApi(
            invoker = invoker,
            actuatorProvider = { simulation.robot },
            sensorsProvider = { simulation.robot },
        )

        var visionUpdates = 0
        val program = object : RobotProgram {
            override val name = "Forward"
            private val onVision = Observer<Color> { visionUpdates++ }
            override fun startProgram(robot: RobotApi) {
                robot.sensors.vision.subscribe(onVision)                 // subscribe (Observer pattern)
                robot.perform(SetTrackVelocitiesCommand(robot.actuator, 100.0, 100.0)) // start driving
            }
            override fun stopProgram(robot: RobotApi) {
                robot.sensors.vision.unsubscribe(onVision)
                robot.perform(SetTrackVelocitiesCommand(robot.actuator, 0.0, 0.0))
            }
        }

        val runner = ProgramRunner(api)
        runner.run(program)

        var reached = false
        repeat(600) {
            simulation.step(1.0 / 60.0)
            if (simulation.objectiveStatus().contains("reached")) {
                reached = true
                return@repeat
            }
        }

        assertTrue(reached, "robot never reached the ball; final=${simulation.objectiveStatus()}")
        assertTrue(visionUpdates > 0, "the subscribed vision observer was never notified")
    }
}
