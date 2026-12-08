package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.Encoder;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.revhub.localizers.RevHubIMU;
import com.pedropathing.revhub.localizers.ThreeWheelIMUConfig;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants
{
  public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
    c.frontLeftName.set("leftFront");
    c.frontRightName.set("rightFront");
    c.backLeftName.set("leftRear");
    c.backRightName.set("rightRear");
    c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
    c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
    c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
    c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
  });
  public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
    c.name.set("pinpoint");
    c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
    c.xPodOffset.set(-4.375);
    c.yPodOffset.set(-6.625);
    c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
    c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
    c.globalDistanceUnit.set(DistanceUnit.INCH);
    c.offsetUnits.set(DistanceUnit.INCH);
  });
  public static ThreeWheelIMUConfig threeWheelIMUConfig = new ThreeWheelIMUConfig(c -> {
    c.leftEncoderName.set("leftRear");
    c.rightEncoderName.set("rightFront");
    c.strafeEncoderName.set("rightRear");
    c.imuName.set("imu");
    c.imu.set(new RevHubIMU(new RevHubOrientationOnRobot(
      RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
      RevHubOrientationOnRobot.UsbFacingDirection.UP
    )));
    c.leftPodY.set(4.5); //4.528439951918962
    c.rightPodY.set(-4.5); //-5.691780560256777
    c.strafePodX.set(-6.75); //-8.269929801388058
    c.forwardTicksToInches.set(0.0020440393225820614);
    c.strafeTicksToInches.set(0.0020220743112309377);
    c.turnTicksToRadians.set(0.005763893668273776);
    c.leftEncoderDirection.set(Encoder.FORWARD);
    c.rightEncoderDirection.set(Encoder.FORWARD);
    c.strafeEncoderDirection.set(Encoder.FORWARD);
  });
  public static ForesightConfig foresightConfig = new ForesightConfig(
    c -> {
      Controller primaryTranslationalForward = Controller.proportional(0.18198282729207615);
      Controller secondaryTranslationalForward = Controller.proportional(0.06723779201371981);
      Controller primaryTranslationalLateral = Controller.proportional(0.2800237210135623);
      Controller secondaryTranslationalLateral = Controller.proportional(0.10346128254288099);
      
      c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
      c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
      
      c.coast.set(Controller.proportionalFeedforward(0.016684093639866487));
      c.brake.set(Controller.proportionalFeedforward(0.014181479593886513));
      
      c.headingFeedback.set(Controller.proportional(3.585147334145881));
      c.headingBrakeCoefficients.set(Vector2D.cartesian(0.0518456553571014, 0.003777624087933774));
      
      c.linearBrakeCoefficients.set(Matrix.diag(0.06349891045820431, 0.06677131081243642));
      c.quadraticBrakeCoefficients.set(Matrix.diag(0.001601503901063326, 0.0013197838694024475));
      
      c.maxAchievableForwardVelocity.set(63.17401145187169);
      c.maxAchievableStrafeVelocity.set(53.566166976605246);
      c.naturalForwardDeceleration.set(31.841004464484925);
      c.naturalStrafeDeceleration.set(53.76637475203294);
    }
  );
  
  public static Follower create(HardwareMap h)
  {
    return new Follower(
      new PinpointLocalizer(h, localizerConfig),
      new Mecanum(h, drivetrainConfig),
      new Foresight(foresightConfig)
    );
  }
}