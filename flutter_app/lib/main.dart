import 'dart:async';
import 'dart:math';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:flutter_tts/flutter_tts.dart';
import 'package:local_auth/local_auth.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'l10n/sukoon_strings.dart';
import 'painters/sukoon_painters.dart';
import 'theme/sukoon_theme.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  SystemChrome.setEnabledSystemUIMode(SystemUiMode.edgeToEdge);
  runApp(const SukoonApp());
}

class SukoonApp extends StatefulWidget {
  const SukoonApp({super.key});

  @override
  State<SukoonApp> createState() => _SukoonAppState();
}

class _SukoonAppState extends State<SukoonApp> {
  bool _darkTheme = true;
  bool _isArabic = false;
  bool _autoConnected = false;
  WallpaperMode _mode = WallpaperMode.koiPond;

  @override
  void initState() {
    super.initState();
    _loadPrefs();
  }

  Future<void> _loadPrefs() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _darkTheme = prefs.getBool('darkTheme') ?? true;
      _isArabic = prefs.getBool('isArabic') ?? false;
    });
  }

  Future<void> _toggleDark() async {
    setState(() => _darkTheme = !_darkTheme);
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('darkTheme', _darkTheme);
  }

  Future<void> _toggleLang() async {
    setState(() => _isArabic = !_isArabic);
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('isArabic', _isArabic);
  }

  @override
  Widget build(BuildContext context) {
    final strings = SukoonStrings(_isArabic);
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: strings.appName,
      theme: buildSukoonTheme(dark: _darkTheme),
      locale: Locale(_isArabic ? 'ar' : 'en'),
      supportedLocales: const [Locale('en'), Locale('ar')],
      localizationsDelegates: const [
        GlobalMaterialLocalizations.delegate,
        GlobalWidgetsLocalizations.delegate,
        GlobalCupertinoLocalizations.delegate,
      ],
      home: Directionality(
        textDirection: _isArabic ? TextDirection.rtl : TextDirection.ltr,
        child: SukoonHomeShell(
          strings: strings,
          darkTheme: _darkTheme,
          autoConnected: _autoConnected,
          mode: _mode,
          onSelectMode: (m) => setState(() => _mode = m),
          onToggleDark: _toggleDark,
          onToggleLang: _toggleLang,
          onToggleAuto: () => setState(() => _autoConnected = !_autoConnected),
        ),
      ),
    );
  }
}

class SukoonHomeShell extends StatelessWidget {
  final SukoonStrings strings;
  final bool darkTheme;
  final bool autoConnected;
  final WallpaperMode mode;
  final ValueChanged<WallpaperMode> onSelectMode;
  final VoidCallback onToggleDark;
  final VoidCallback onToggleLang;
  final VoidCallback onToggleAuto;

  const SukoonHomeShell({
    super.key,
    required this.strings,
    required this.darkTheme,
    required this.autoConnected,
    required this.mode,
    required this.onSelectMode,
    required this.onToggleDark,
    required this.onToggleLang,
    required this.onToggleAuto,
  });

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Scaffold(
      appBar: AppBar(
        title: Text(strings.appName),
        actions: [
          TextButton(
            onPressed: onToggleLang,
            child: Text(strings.arabicToggle),
          ),
          IconButton(
            icon: Icon(darkTheme ? Icons.light_mode : Icons.dark_mode),
            onPressed: onToggleDark,
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Container(
            padding: const EdgeInsets.all(20),
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(24),
              gradient: const LinearGradient(
                colors: [Color(0xFF101929), Color(0xFF070C14)],
              ),
              border: Border.all(
                color: autoConnected
                    ? SukoonColors.emeraldSafe
                    : SukoonColors.obsidianBorder,
              ),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Icon(
                      Icons.directions_car_rounded,
                      color: autoConnected
                          ? SukoonColors.emeraldSafe
                          : scheme.primary,
                    ),
                    const SizedBox(width: 8),
                    Text(
                      autoConnected ? strings.autoLinked : strings.autoStandby,
                      style: Theme.of(context)
                          .textTheme
                          .titleMedium
                          ?.copyWith(color: SukoonColors.moonIvory),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Text(
                  strings.tagline,
                  style: Theme.of(context)
                      .textTheme
                      .bodyMedium
                      ?.copyWith(color: SukoonColors.mistSilver),
                ),
                const SizedBox(height: 16),
                Row(
                  children: [
                    Expanded(
                      child: FilledButton.icon(
                        onPressed: () {
                          Navigator.of(context).push(
                            MaterialPageRoute(
                              builder: (_) => SukoonLiveLockPage(
                                strings: strings,
                                initialMode: mode,
                                autoConnected: autoConnected,
                              ),
                            ),
                          );
                        },
                        icon: const Icon(Icons.lock_rounded),
                        label: Text(strings.openLock),
                      ),
                    ),
                    const SizedBox(width: 10),
                    OutlinedButton(
                      onPressed: onToggleAuto,
                      child: Text(strings.simAuto),
                    ),
                  ],
                ),
              ],
            ),
          ),
          const SizedBox(height: 18),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: WallpaperMode.values.map((m) {
              return ChoiceChip(
                label: Text(strings.wallpaperName(m)),
                selected: mode == m,
                onSelected: (_) => onSelectMode(m),
              );
            }).toList(),
          ),
        ],
      ),
    );
  }
}

class SukoonLiveLockPage extends StatefulWidget {
  final SukoonStrings strings;
  final WallpaperMode initialMode;
  final bool autoConnected;

  const SukoonLiveLockPage({
    super.key,
    required this.strings,
    required this.initialMode,
    required this.autoConnected,
  });

  @override
  State<SukoonLiveLockPage> createState() => _SukoonLiveLockPageState();
}

class _SukoonLiveLockPageState extends State<SukoonLiveLockPage> {
  final _localAuth = LocalAuthentication();
  final _tts = FlutterTts();
  late WallpaperMode _mode;
  late Timer _timer;
  double _time = 0;
  Offset? _touch;
  bool _landscape = false;
  bool _smiling = false;

  late final List<KoiModel> _koi;
  final List<RippleModel> _ripples = [];

  @override
  void initState() {
    super.initState();
    _mode = widget.initialMode;
    final rng = Random(7);
    final colors = [
      (const Color(0xFFE85D4A), const Color(0xFFF6EFE2)),
      (const Color(0xFFE6B86A), const Color(0xFFFFF4D8)),
      (const Color(0xFF4FD1C5), const Color(0xFF0E2933)),
    ];
    _koi = List.generate(7, (i) {
      final pal = colors[i % colors.length];
      final ang = rng.nextDouble() * pi * 2;
      return KoiModel(
        x: 0.2 + rng.nextDouble() * 0.6,
        y: 0.2 + rng.nextDouble() * 0.6,
        vx: cos(ang) * 0.05,
        vy: sin(ang) * 0.05,
        phase: rng.nextDouble() * 10,
        size: 0.85 + rng.nextDouble() * 0.35,
        body: pal.$1,
        spot: pal.$2,
      );
    });

    _timer = Timer.periodic(const Duration(milliseconds: 33), (_) {
      setState(() {
        _time += 0.033;
        for (final k in _koi) {
          k.x += k.vx * 0.033;
          k.y += k.vy * 0.033;
          k.phase += 0.22;
          if (k.x < 0.08 || k.x > 0.92) k.vx = -k.vx;
          if (k.y < 0.08 || k.y > 0.92) k.vy = -k.vy;
        }
        _ripples.removeWhere((r) => r.alpha <= 0.02);
        for (final r in _ripples) {
          r.radius += 3.6;
          r.alpha -= 0.025;
        }
      });
    });
  }

  @override
  void dispose() {
    _timer.cancel();
    _tts.stop();
    super.dispose();
  }

  Future<void> _authenticateBiometric() async {
    try {
      final ok = await _localAuth.authenticate(
        localizedReason: widget.strings.biometric,
        options: const AuthenticationOptions(biometricOnly: true),
      );
      if (ok && mounted) Navigator.pop(context);
    } catch (_) {
      if (mounted) Navigator.pop(context);
    }
  }

  @override
  Widget build(BuildContext context) {
    final now = TimeOfDay.now();
    return Scaffold(
      backgroundColor: SukoonColors.obsidianVoid,
      body: GestureDetector(
        onPanDown: (d) {
          setState(() {
            _touch = d.localPosition;
            _ripples.add(RippleModel(
              d.localPosition.dx,
              d.localPosition.dy,
              SukoonColors.celadonTeal,
            ));
            if (_mode == WallpaperMode.aiCompanion) {
              _smiling = !_smiling;
              _tts.setLanguage(widget.strings.isArabic ? 'ar-SA' : 'en-US');
              _tts.speak(
                widget.strings.isArabic
                    ? 'مرحباً بك، أنا نور مساعدك المحلي.'
                    : 'Hello, I am Noor, your offline companion.',
              );
            }
          });
        },
        onPanUpdate: (d) => setState(() => _touch = d.localPosition),
        onPanEnd: (_) => setState(() => _touch = null),
        child: Stack(
          children: [
            Positioned.fill(
              child: CustomPaint(
                painter: _mode == WallpaperMode.grassField
                    ? GrassFieldPainter(time: _time, touch: _touch)
                    : _mode == WallpaperMode.aiCompanion
                        ? AiRobotPainter(
                            time: _time,
                            accent: SukoonColors.celadonTeal,
                            smiling: _smiling,
                          )
                        : KoiPondPainter(
                            koiList: _koi,
                            ripples: _ripples,
                            time: _time,
                          ),
              ),
            ),
            SafeArea(
              child: Column(
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      IconButton(
                        icon: const Icon(Icons.arrow_back_rounded,
                            color: Colors.white),
                        onPressed: () => Navigator.pop(context),
                      ),
                      if (_mode == WallpaperMode.wallWatch)
                        IconButton(
                          icon: const Icon(Icons.screen_rotation_rounded,
                              color: SukoonColors.celadonTeal),
                          onPressed: () =>
                              setState(() => _landscape = !_landscape),
                        ),
                    ],
                  ),
                  RotatedBox(
                    quarterTurns: _landscape ? 1 : 0,
                    child: Text(
                      '${now.hour.toString().padLeft(2, '0')}:${now.minute.toString().padLeft(2, '0')}',
                      style: Theme.of(context)
                          .textTheme
                          .displayLarge
                          ?.copyWith(color: SukoonColors.moonIvory),
                    ),
                  ),
                  const Spacer(),
                  Padding(
                    padding: const EdgeInsets.all(16),
                    child: Row(
                      children: [
                        Expanded(
                          child: FilledButton.icon(
                            onPressed: () => Navigator.pop(context),
                            icon: Icon(widget.autoConnected
                                ? Icons.lock_open_rounded
                                : Icons.directions_car_rounded),
                            label: Text(widget.strings.unlockAuto),
                          ),
                        ),
                        const SizedBox(width: 10),
                        IconButton.filledTonal(
                          onPressed: _authenticateBiometric,
                          icon: const Icon(Icons.fingerprint_rounded),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
