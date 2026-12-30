import 'dart:math';
import 'package:flutter/material.dart';

class KoiModel {
  double x, y, vx, vy, phase, size;
  Color body, spot;
  KoiModel({
    required this.x,
    required this.y,
    required this.vx,
    required this.vy,
    required this.phase,
    required this.size,
    required this.body,
    required this.spot,
  });
}

class RippleModel {
  double x, y, radius, alpha;
  Color color;
  RippleModel(this.x, this.y, this.color)
      : radius = 10,
        alpha = 0.85;
}

class KoiPondPainter extends CustomPainter {
  final List<KoiModel> koiList;
  final List<RippleModel> ripples;
  final double time;

  KoiPondPainter({
    required this.koiList,
    required this.ripples,
    required this.time,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final bgPaint = Paint()
      ..shader = const RadialGradient(
        center: Alignment(0, -0.35),
        radius: 1.1,
        colors: [Color(0xFF0A1D2C), Color(0xFF050E17), Color(0xFF03070C)],
      ).createShader(Offset.zero & size);
    canvas.drawRect(Offset.zero & size, bgPaint);

    // Draw Koi fish with sinusoidal swimming tail
    for (final k in koiList) {
      final px = k.x * size.width;
      final py = k.y * size.height;
      final angle = atan2(k.vy, k.vx);
      final wag = sin(k.phase) * 8 * k.size;

      canvas.save();
      canvas.translate(px, py);
      canvas.rotate(angle);

      final tail = Path()
        ..moveTo(-18 * k.size, wag * 0.3)
        ..quadraticBezierTo(-38 * k.size, -12 * k.size + wag, -46 * k.size, wag)
        ..quadraticBezierTo(-38 * k.size, 12 * k.size + wag, -18 * k.size, wag * 0.3)
        ..close();
      canvas.drawPath(tail, Paint()..color = k.body.withValues(alpha: 0.55));

      final body = Path()
        ..moveTo(22 * k.size, 0)
        ..cubicTo(18 * k.size, -11 * k.size, -6 * k.size, -10 * k.size, -22 * k.size, wag * 0.35)
        ..cubicTo(-6 * k.size, 10 * k.size, 18 * k.size, 11 * k.size, 22 * k.size, 0)
        ..close();
      canvas.drawPath(body, Paint()..color = k.body);
      canvas.drawCircle(Offset(5 * k.size, -2 * k.size), 4.2 * k.size, Paint()..color = k.spot);
      canvas.restore();
    }

    // Draw expanding water ripples
    for (final r in ripples) {
      canvas.drawCircle(
        Offset(r.x, r.y),
        r.radius,
        Paint()
          ..style = PaintingStyle.stroke
          ..strokeWidth = 2.2 * r.alpha
          ..color = r.color.withValues(alpha: r.alpha * 0.65),
      );
    }
  }

  @override
  bool shouldRepaint(covariant KoiPondPainter oldDelegate) => true;
}

class GrassFieldPainter extends CustomPainter {
  final double time;
  final Offset? touch;
  GrassFieldPainter({required this.time, this.touch});

  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawRect(
      Offset.zero & size,
      Paint()
        ..shader = const LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [Color(0xFF05080F), Color(0xFF0B2223), Color(0xFF051011)],
        ).createShader(Offset.zero & size),
    );

    final bladePaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round;

    const count = 88;
    for (int i = 0; i < count; i++) {
      final bx = (i / count) * size.width;
      final depth = (i % 5) / 4.0;
      final h = size.height * (0.24 + depth * 0.24);
      double bend = sin(time * 1.4 + i * 0.37) * 18;
      if (touch != null) {
        final dist = (touch!.dx - bx).abs();
        if (dist < size.width * 0.24) {
          final push = (1 - dist / (size.width * 0.24)) * 75;
          bend += bx < touch!.dx ? -push : push;
        }
      }
      final path = Path()
        ..moveTo(bx, size.height)
        ..quadraticBezierTo(bx + bend * 0.35, size.height - h * 0.55, bx + bend, size.height - h);
      bladePaint
        ..strokeWidth = 2 + depth * 2.5
        ..color = Color.lerp(const Color(0xFF103632), const Color(0xFF4FD1C5), depth * 0.55)!;
      canvas.drawPath(path, bladePaint);
    }
  }

  @override
  bool shouldRepaint(covariant GrassFieldPainter oldDelegate) => true;
}

class AiRobotPainter extends CustomPainter {
  final double time;
  final Color accent;
  final bool smiling;
  AiRobotPainter({required this.time, required this.accent, required this.smiling});

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final cy = size.height * 0.44 + sin(time * 2.0) * 8;
    final r = min(size.width, size.height) * 0.22;

    canvas.drawCircle(
      Offset(cx, cy),
      r * 1.9,
      Paint()
        ..shader = RadialGradient(
          colors: [accent.withValues(alpha: 0.26), Colors.transparent],
        ).createShader(Rect.fromCircle(center: Offset(cx, cy), radius: r * 1.9)),
    );
    canvas.drawCircle(Offset(cx, cy), r, Paint()..color = const Color(0xFF141C2A));
    canvas.drawCircle(
      Offset(cx, cy),
      r,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2
        ..color = accent.withValues(alpha: 0.45),
    );

    final visor = RRect.fromRectAndRadius(
      Rect.fromCenter(center: Offset(cx, cy - 3), width: r * 1.42, height: r * 0.84),
      Radius.circular(r * 0.38),
    );
    canvas.drawRRect(visor, Paint()..color = const Color(0xFF04070D));

    final eyePaint = Paint()
      ..color = accent
      ..strokeWidth = 6
      ..strokeCap = StrokeCap.round
      ..style = smiling ? PaintingStyle.stroke : PaintingStyle.fill;

    for (final dir in [-1.0, 1.0]) {
      final ex = cx + dir * r * 0.32;
      if (smiling) {
        final arc = Path()
          ..moveTo(ex - r * 0.16, cy)
          ..quadraticBezierTo(ex, cy - r * 0.22, ex + r * 0.16, cy);
        canvas.drawPath(arc, eyePaint);
      } else {
        canvas.drawRRect(
          RRect.fromRectAndRadius(
            Rect.fromCenter(center: Offset(ex, cy - 3), width: r * 0.24, height: r * 0.30),
            Radius.circular(r * 0.12),
          ),
          eyePaint,
        );
      }
    }
  }

  @override
  bool shouldRepaint(covariant AiRobotPainter oldDelegate) => true;
}
