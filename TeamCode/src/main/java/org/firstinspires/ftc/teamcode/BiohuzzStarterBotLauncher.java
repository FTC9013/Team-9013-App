/*   MIT License
 *   Copyright (c) [2026] [Base 10 Assets, LLC]
 *
 *   Permission is hereby granted, free of charge, to any person obtaining a copy
 *   of this software and associated documentation files (the "Software"), to deal
 *   in the Software without restriction, including without limitation the rights
 *   to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *   copies of the Software, and to permit persons to whom the Software is
 *   furnished to do so, subject to the following conditions:
 
 *   The above copyright notice and this permission notice shall be included in all
 *   copies or substantial portions of the Software.
 
 *   THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *   IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *   FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *   AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *   LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *   OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *   SOFTWARE.
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;


public class BiohuzzStarterBotLauncher
{
  
  // Declare OpMode members.
  
  private DcMotorEx launcher = null;
  private CRServo windmillServo = null;
  
  
  /*
   * These two variables are used to control the velocity of the launcher motor.
   * They are both in encoder ticks per second. The motors we use in the FIRST Tech Challenge
   * have encoders with a resolution of 28 ticks per revolution. We can convert this to RPM
   * by dividing the value by 28, to get to revolutions per second, before multiplying by 60
   * to get revolutions per minute.
   * We pass the target velocity variable to our motor to set the goal. We use the min velocity
   * in the launch() function to only run the windmill servo when the motor is spinning fast
   * enough to make a successful throw.
   */
  public final int LAUNCHER_TARGET_VELOCITY = 1250; //2678 RPM
  public final int LAUNCHER_MIN_VELOCITY = 1200; //2571 RPM
  
  public void startWindmill()
  {
    windmillServo.setPower(1);
  }
  
  public void stopWindmill()
  {
    windmillServo.setPower(0);
  }
  
  /*
   * Code to run ONCE when the driver hits INIT
   */
  public BiohuzzStarterBotLauncher(HardwareMap hardwareMap)
  {
    
    /*
     * Initialize the hardware variables. Note that the strings used here as parameters
     * to 'get' must correspond to the names assigned during the robot configuration
     * step.
     */
    
    launcher = hardwareMap.get(DcMotorEx.class, "launcher");
    windmillServo = hardwareMap.get(CRServo.class, "windmillServo");
    
    
    
    /*
     * Here we set our launcher to the RUN_USING_ENCODER runmode.
     * If you notice that you have no control over the velocity of the motor, it just jumps
     * right to a number much higher than your set point, make sure that your encoders are plugged
     * into the port right beside the motor itself. And that the motors polarity is consistent
     * through any wiring.
     */
    
    launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    
    launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));
    
    /*
     * set Feeders to an initial value to initialize the servo controller
     */
    windmillServo.setPower(0);
    
    /*
     * Much like our drivetrain motors, we set the right intake servo to reverse so that both
     * servos work to pull elements into the intake.
     */
    windmillServo.setDirection(DcMotorSimple.Direction.REVERSE);
  }
  
  /*
   * Code to run REPEATEDLY after the driver hits START but before they hit STOP
   */
  void startLaunching()
  {
    launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
  }
  
  void shutdown()
  {
    launcher.setVelocity(0);
    launcher.setPower(0);
    windmillServo.setPower(0);
  }
  
  void feedLauncher()
  {
    /*
     * Here we ask if the driver is currently pressing the right bumper, AND the launcher is
     * spinning fast enough to make a successful shot. If it is, then we will turn on the
     * windmill servo to start feeding the elements into the launcher motor. We also
     * add some power to the intake power. This can sometimes help dislodge stuck elements from
     * inside the hopper.
     */
    if (launcher.getVelocity() > LAUNCHER_MIN_VELOCITY)
    {
      windmillServo.setPower(1);
    } else
    {
      windmillServo.setPower(0);
    }
  }
}