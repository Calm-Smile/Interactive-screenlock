import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

class SukoonColors {
  static const obsidianVoid = Color(0xFF06080D);
  static const obsidianSurface = Color(0xFF0C1119);
  static const obsidianCard = Color(0xFF121926);
  static const obsidianBorder = Color(0xFF263246);
  static const champagneGold = Color(0xFFE6B86A);
  static const celadonTeal = Color(0xFF4FD1C5);
  static const vermilionKoi = Color(0xFFE85D4A);
  static const emeraldSafe = Color(0xFF48BB78);
  static const moonIvory = Color(0xFFF4EFE6);
  static const mistSilver = Color(0xFFA9B4C6);
}

ThemeData buildSukoonTheme({required bool dark}) {
  final baseScheme = dark
      ? const ColorScheme.dark(
          primary: SukoonColors.champagneGold,
          onPrimary: SukoonColors.obsidianVoid,
          secondary: SukoonColors.celadonTeal,
          onSecondary: SukoonColors.obsidianVoid,
          surface: SukoonColors.obsidianSurface,
          onSurface: SukoonColors.moonIvory,
          outline: SukoonColors.obsidianBorder,
        )
      : const ColorScheme.light(
          primary: Color(0xFF8C6223),
          secondary: Color(0xFF14746F),
          surface: Color(0xFFFCFBF8),
          onSurface: Color(0xFF141821),
        );

  final amiriTextTheme = GoogleFonts.amiriTextTheme(
    dark ? ThemeData.dark().textTheme : ThemeData.light().textTheme,
  );

  return ThemeData(
    useMaterial3: true,
    colorScheme: baseScheme,
    scaffoldBackgroundColor:
        dark ? SukoonColors.obsidianVoid : const Color(0xFFF5F2EC),
    textTheme: amiriTextTheme,
    fontFamily: GoogleFonts.amiri().fontFamily,
  );
}
