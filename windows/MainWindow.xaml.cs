using System.Diagnostics;
using System.IO;
using System.Net.Http;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media;
using System.Windows.Media.Imaging;

namespace AnimeFlix.Windows;

public partial class MainWindow : Window
{
    private const string GokuImageUrl = "https://dragonball-api.com/characters/goku_normal.webp";
    private static readonly HttpClient Http = new();
    private readonly List<TitleItem> _catalog = new()
    {
        new("One Piece", "Anime", "Aventura", "1999", "Acompanhe Luffy e sua tripulação em busca do maior tesouro dos mares."),
        new("Demon Slayer", "Anime", "Ação", "2019", "Tanjiro luta contra demônios para salvar sua irmã."),
        new("Jujutsu Kaisen", "Anime", "Ação", "2020", "Jovens feiticeiros enfrentam maldições perigosas."),
        new("Naruto Shippuden", "Anime", "Aventura", "2007", "Naruto continua sua jornada para se tornar Hokage."),
        new("Attack on Titan", "Anime", "Drama", "2013", "A humanidade luta para sobreviver cercada por titãs."),
        new("Spy x Family", "Anime", "Comédia", "2022", "Uma família improvável esconde segredos e vive missões."),
        new("Interestelar", "Filme", "Ficção científica", "2014", "Uma equipe viaja pelo espaço em busca de um futuro para a humanidade."),
        new("A Origem", "Filme", "Suspense", "2010", "Um especialista invade sonhos para realizar uma missão impossível."),
        new("Stranger Things", "Série", "Mistério", "2016", "Um grupo de amigos encontra fenômenos sobrenaturais em sua cidade."),
        new("Wandinha", "Série", "Mistério", "2022", "Wandinha investiga mistérios em uma escola nada comum.")
    };

    private string _selectedType = "Todos";
    private string _profileName = "Meu perfil";
    private BitmapImage? _gokuBitmap;

    public MainWindow()
    {
        InitializeComponent();
        _profileName = ReadProfileName();
        RenderCatalog();
        _ = LoadGokuImageAsync();
    }

    private async Task LoadGokuImageAsync()
    {
        try
        {
            var bytes = await Http.GetByteArrayAsync(GokuImageUrl);
            using var stream = new MemoryStream(bytes);
            var bitmap = new BitmapImage();
            bitmap.BeginInit();
            bitmap.CacheOption = BitmapCacheOption.OnLoad;
            bitmap.StreamSource = stream;
            bitmap.EndInit();
            bitmap.Freeze();
            _gokuBitmap = bitmap;
            await Dispatcher.InvokeAsync(() => HeaderGokuImage.Source = bitmap);
        }
        catch
        {
            // Mantém o avatar com o símbolo "悟" quando não houver internet.
        }
    }

    private void OnSearchChanged(object sender, TextChangedEventArgs e) => RenderCatalog();

    private void OnFilterClick(object sender, RoutedEventArgs e)
    {
        if (sender is Button button && button.Tag is string type)
        {
            _selectedType = type;
            RenderCatalog();
        }
    }

    private void RenderCatalog()
    {
        if (TitlesPanel is null) return;
        TitlesPanel.Children.Clear();
        var term = SearchBox?.Text?.Trim() ?? "";
        var matches = _catalog.Where(item =>
            (_selectedType == "Todos" || item.Type == _selectedType) &&
            (item.Name.Contains(term, StringComparison.OrdinalIgnoreCase) ||
             item.Genre.Contains(term, StringComparison.OrdinalIgnoreCase))).ToList();

        if (matches.Count == 0)
        {
            TitlesPanel.Children.Add(new TextBlock
            {
                Text = "Nenhum título encontrado.",
                Foreground = Brushes.White,
                FontSize = 16,
                Margin = new Thickness(4, 24, 0, 0)
            });
        }

        foreach (var item in matches)
        {
            var card = new Border
            {
                Background = new SolidColorBrush(Color.FromRgb(25, 23, 37)),
                CornerRadius = new CornerRadius(15),
                Padding = new Thickness(16),
                Margin = new Thickness(0, 0, 0, 11),
                Cursor = Cursors.Hand
            };
            var grid = new Grid();
            grid.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(60) });
            grid.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(1, GridUnitType.Star) });
            grid.ColumnDefinitions.Add(new ColumnDefinition { Width = GridLength.Auto });

            var mark = new Border
            {
                Width = 52, Height = 52, CornerRadius = new CornerRadius(12),
                Background = new SolidColorBrush(Color.FromRgb(57, 38, 84)),
                Child = new TextBlock
                {
                    Text = item.Type == "Anime" ? "ア" : item.Type == "Filme" ? "▶" : "TV",
                    Foreground = new SolidColorBrush(Color.FromRgb(178, 139, 255)),
                    FontSize = 22, FontWeight = FontWeights.Bold,
                    HorizontalAlignment = HorizontalAlignment.Center,
                    VerticalAlignment = VerticalAlignment.Center
                }
            };
            grid.Children.Add(mark);

            var info = new StackPanel { VerticalAlignment = VerticalAlignment.Center, Margin = new Thickness(12, 0, 0, 0) };
            info.Children.Add(new TextBlock { Text = item.Name, Foreground = Brushes.White, FontSize = 17, FontWeight = FontWeights.SemiBold });
            info.Children.Add(new TextBlock { Text = $"{item.Type}  •  {item.Genre}  •  {item.Year}", Foreground = new SolidColorBrush(Color.FromRgb(183, 177, 199)), FontSize = 12, Margin = new Thickness(0, 4, 0, 0) });
            Grid.SetColumn(info, 1);
            grid.Children.Add(info);

            var arrow = new TextBlock { Text = "›", Foreground = new SolidColorBrush(Color.FromRgb(164, 122, 255)), FontSize = 28, VerticalAlignment = VerticalAlignment.Center };
            Grid.SetColumn(arrow, 2);
            grid.Children.Add(arrow);

            card.Child = grid;
            card.MouseLeftButtonUp += (_, _) => OpenDetails(item);
            TitlesPanel.Children.Add(card);
        }
    }

    private void OpenDetails(TitleItem item)
    {
        var details = new Window
        {
            Title = item.Name,
            Owner = this,
            Width = 520,
            Height = 370,
            WindowStartupLocation = WindowStartupLocation.CenterOwner,
            ResizeMode = ResizeMode.NoResize,
            Background = new SolidColorBrush(Color.FromRgb(18, 16, 27)),
            Foreground = Brushes.White
        };
        var panel = new StackPanel { Margin = new Thickness(28) };
        panel.Children.Add(new TextBlock { Text = item.Name, FontSize = 28, FontWeight = FontWeights.Bold, Foreground = new SolidColorBrush(Color.FromRgb(178, 139, 255)), TextWrapping = TextWrapping.Wrap });
        panel.Children.Add(new TextBlock { Text = $"{item.Type}  •  {item.Year}  •  {item.Genre}", Foreground = Brushes.LightGray, Margin = new Thickness(0, 8, 0, 22) });
        panel.Children.Add(new TextBlock { Text = item.Description, FontSize = 16, TextWrapping = TextWrapping.Wrap, Margin = new Thickness(0, 0, 0, 24) });
        var watch = new Button { Content = "Encontrar onde assistir legalmente", Padding = new Thickness(16, 12, 16, 12), Background = new SolidColorBrush(Color.FromRgb(117, 70, 200)), Foreground = Brushes.White, BorderThickness = new Thickness(0), HorizontalAlignment = HorizontalAlignment.Left, Cursor = Cursors.Hand };
        watch.Click += (_, _) =>
        {
            var url = "https://www.justwatch.com/br/busca?q=" + Uri.EscapeDataString(item.Name);
            Process.Start(new ProcessStartInfo(url) { UseShellExecute = true });
        };
        panel.Children.Add(watch);
        panel.Children.Add(new TextBlock { Text = "O AnimeFlix não hospeda filmes ou episódios. A disponibilidade depende dos serviços oficiais.", Foreground = Brushes.Gray, FontSize = 11, TextWrapping = TextWrapping.Wrap, Margin = new Thickness(0, 18, 0, 0) });
        details.Content = panel;
        details.ShowDialog();
    }

    private void OnProfileClick(object sender, RoutedEventArgs e)
    {
        var dialog = new Window
        {
            Title = "Meu perfil",
            Owner = this,
            Width = 360,
            Height = 420,
            WindowStartupLocation = WindowStartupLocation.CenterOwner,
            ResizeMode = ResizeMode.NoResize,
            Background = new SolidColorBrush(Color.FromRgb(25, 23, 37)),
            Foreground = Brushes.White
        };
        var panel = new StackPanel { Margin = new Thickness(24), HorizontalAlignment = HorizontalAlignment.Center };
        var avatar = new Border { Width = 116, Height = 116, CornerRadius = new CornerRadius(58), Background = new SolidColorBrush(Color.FromRgb(57, 38, 84)), ClipToBounds = true, Child = new Image { Source = _gokuBitmap, Stretch = Stretch.UniformToFill } };
        panel.Children.Add(avatar);
        panel.Children.Add(new TextBlock { Text = "Foto de perfil do Goku", Foreground = Brushes.White, FontSize = 15, Margin = new Thickness(0, 16, 0, 12), HorizontalAlignment = HorizontalAlignment.Center });
        var nameBox = new TextBox { Text = _profileName, Width = 270, Padding = new Thickness(10), FontSize = 14, Background = new SolidColorBrush(Color.FromRgb(36, 32, 48)), Foreground = Brushes.White, BorderBrush = new SolidColorBrush(Color.FromRgb(105, 83, 145)) };
        panel.Children.Add(nameBox);
        var save = new Button { Content = "Salvar", Width = 120, Padding = new Thickness(12), Margin = new Thickness(0, 18, 0, 0), Background = new SolidColorBrush(Color.FromRgb(117, 70, 200)), Foreground = Brushes.White, BorderThickness = new Thickness(0), Cursor = Cursors.Hand };
        save.Click += (_, _) =>
        {
            _profileName = string.IsNullOrWhiteSpace(nameBox.Text) ? "Meu perfil" : nameBox.Text.Trim();
            SaveProfileName(_profileName);
            dialog.Close();
        };
        panel.Children.Add(save);
        dialog.Content = panel;
        dialog.ShowDialog();
    }

    private static string ProfilePath
    {
        get
        {
            var folder = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "AnimeFlix");
            Directory.CreateDirectory(folder);
            return Path.Combine(folder, "profile.txt");
        }
    }

    private static string ReadProfileName()
    {
        try { return File.Exists(ProfilePath) ? File.ReadAllText(ProfilePath).Trim() : "Meu perfil"; }
        catch { return "Meu perfil"; }
    }

    private static void SaveProfileName(string name)
    {
        try { File.WriteAllText(ProfilePath, name); } catch { /* O app continua funcionando sem salvar preferências. */ }
    }

    private sealed record TitleItem(string Name, string Type, string Genre, string Year, string Description);
}