const API = 'https://site.api.espn.com/apis/site/v2/sports/soccer/';

const LEAGUES = {
  'eng.1': 'الدوري الإنجليزي', 'esp.1': 'الدوري الإسباني', 'ita.1': 'الدوري الإيطالي',
  'ger.1': 'الدوري الألماني', 'fra.1': 'الدوري الفرنسي', 'uefa.champions': 'دوري أبطال أوروبا',
  'uefa.europa': 'الدوري الأوروبي', 'ksa.1': 'دوري روشن السعودي'
};

// أضف أي فريق ناقص هنا: الاسم الإنجليزي كما يظهر في التطبيق ثم العربي
const TEAMS = {
  'Arsenal':'أرسنال','Aston Villa':'أستون فيلا','AFC Bournemouth':'بورنموث','Brentford':'برينتفورد',
  'Brighton & Hove Albion':'برايتون','Chelsea':'تشيلسي','Coventry City':'كوفنتري سيتي','Crystal Palace':'كريستال بالاس',
  'Everton':'إيفرتون','Fulham':'فولهام','Hull City':'هال سيتي','Ipswich Town':'إيبسويتش','Leeds United':'ليدز يونايتد',
  'Liverpool':'ليفربول','Manchester City':'مانشستر سيتي','Manchester United':'مانشستر يونايتد',
  'Newcastle United':'نيوكاسل','Nottingham Forest':'نوتنغهام فورست','Sunderland':'سندرلاند','Tottenham Hotspur':'توتنهام',
  'Real Madrid':'ريال مدريد','Barcelona':'برشلونة','Atlético Madrid':'أتلتيكو مدريد','Athletic Club':'أتلتيك بلباو',
  'Real Sociedad':'ريال سوسيداد','Real Betis':'ريال بيتيس','Sevilla':'إشبيلية','Valencia':'فالنسيا','Villarreal':'فياريال',
  'Juventus':'يوفنتوس','Internazionale':'إنتر ميلان','AC Milan':'ميلان','Napoli':'نابولي','AS Roma':'روما',
  'Lazio':'لاتسيو','Atalanta':'أتالانتا','Fiorentina':'فيورنتينا',
  'Bayern Munich':'بايرن ميونخ','Borussia Dortmund':'بوروسيا دورتموند','Bayer Leverkusen':'باير ليفركوزن','RB Leipzig':'لايبزيغ',
  'Paris Saint-Germain':'باريس سان جيرمان','Marseille':'مارسيليا','Lyon':'ليون','AS Monaco':'موناكو','Lille':'ليل',
  'Al Hilal':'الهلال','Al Nassr':'النصر','Al Ittihad':'الاتحاد','Al Ahli':'الأهلي',
  'Benfica':'بنفيكا','FC Porto':'بورتو','Sporting CP':'سبورتينغ','Ajax Amsterdam':'أياكس','PSV Eindhoven':'آيندهوفن'
};

const ar = team => TEAMS[team.displayName] || team.shortDisplayName || team.displayName;

async function getJSON(url) {
  const ctl = new AbortController();
  const timer = setTimeout(() => ctl.abort(), 10000);
  try {
    const r = await fetch(url, { signal: ctl.signal, cache: 'no-store' });
    if (!r.ok) throw new Error('HTTP ' + r.status);
    return await r.json();
  } finally { clearTimeout(timer); }
}

function parseEvent(e) {
  const c = e.competitions[0].competitors;
  const side = s => {
    const x = c.find(t => t.homeAway === s);
    return { id: x.team.id, name: ar(x.team), logo: x.team.logo || '', score: x.score ?? '0',
             color: '#' + (x.team.color || '1d4ed8') };
  };
  return { id: e.id, date: e.date, state: e.status.type.state, status: e.status.type.name,
           clock: e.status.clock || 0, home: side('home'), away: side('away') };
}

const scoreboard = async league =>
  ((await getJSON(API + league + '/scoreboard')).events || []).map(parseEvent);

function periodName(m) {
  if (m.state === 'pre') return 'لم تبدأ';
  if (m.state === 'post') return 'انتهت المباراة';
  const s = m.status;
  if (s.includes('HALFTIME')) return 'استراحة';
  if (s.includes('SHOOTOUT')) return 'ركلات الترجيح';
  if (s.includes('OVERTIME') || s.includes('EXTRA')) return 'الوقت الإضافي';
  if (s.includes('SECOND')) return 'الشوط الثاني';
  if (s.includes('FIRST')) return 'الشوط الأول';
  return 'مباشر';
}

const isTicking = m => m.state === 'in' && !/HALFTIME|SHOOTOUT|END_|DELAY|SUSPEND/.test(m.status);

const config = () => window.Android ? JSON.parse(Android.config())
  : { league: 'eng.1', eventId: '', scale: 1, delay: 0, stats: 'cycle' };
