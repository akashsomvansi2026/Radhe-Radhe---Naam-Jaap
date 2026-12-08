param([Parameter(Mandatory)][string]$JobsPath)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName PresentationCore,WindowsBase
$culture = [System.Globalization.CultureInfo]::GetCultureInfo('hi-IN')
$family = [System.Windows.Media.FontFamily]::new('Nirmala UI')
foreach ($job in (Get-Content -Raw -Encoding UTF8 -LiteralPath $JobsPath | ConvertFrom-Json)) {
    $weight = [System.Windows.FontWeights]::Normal
    if ($job.bold) { $weight = [System.Windows.FontWeights]::Bold }
    $type = [System.Windows.Media.Typeface]::new($family, [System.Windows.FontStyles]::Normal, $weight, [System.Windows.FontStretches]::Normal)
    $color = [System.Windows.Media.ColorConverter]::ConvertFromString($job.color)
    $brush = [System.Windows.Media.SolidColorBrush]::new($color)
    $size = [int]$job.size
    do {
        $text = [System.Windows.Media.FormattedText]::new(
            $job.text, $culture, [System.Windows.FlowDirection]::LeftToRight, $type, $size, $brush, 1.0)
        $size--
    } while ($text.Width -gt $job.width - 12 -and $size -gt 12)
    if ($size + 1 -lt $job.minimum -or $text.Height -gt $job.height - 8) {
        throw "Typography does not fit: $($job.text)"
    }
    $visual = [System.Windows.Media.DrawingVisual]::new()
    $draw = $visual.RenderOpen()
    $point = [System.Windows.Point]::new(($job.width - $text.Width) / 2, ($job.height - $text.Height) / 2)
    $draw.DrawText($text, $point)
    $draw.Close()
    $bitmap = [System.Windows.Media.Imaging.RenderTargetBitmap]::new(
        $job.width, $job.height, 96, 96, [System.Windows.Media.PixelFormats]::Pbgra32)
    $bitmap.Render($visual)
    $encoder = [System.Windows.Media.Imaging.PngBitmapEncoder]::new()
    $encoder.Frames.Add([System.Windows.Media.Imaging.BitmapFrame]::Create($bitmap))
    $stream = [IO.File]::Create($job.path)
    try { $encoder.Save($stream) } finally { $stream.Dispose() }
}
