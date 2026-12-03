#!/usr/bin/env python3
"""Rebuild BharatSeva Hub screen concepts in the FIRST user reference's visual language.
Deterministic SVG-to-PNG previews, not emulator captures. Actual UI is native Compose.
"""
from __future__ import annotations
from pathlib import Path
import html
import shutil
import cairosvg

HERE=Path(__file__).resolve().parent
OUT=HERE/'mockups'
OUT.mkdir(exist_ok=True)
W,H=450,1000

TILES=[('Travel','travel','#087B46','#EAF8ED','#DFF2E3'),('Documents','document','#3275EA','#F1F8FF','#DDEBFF'),
('Jobs','jobs','#F27E00','#FFF8EA','#FFEBCF'),('Exams','exams','#6831BD','#F7F0FF','#EAE0FF'),
('Health','health','#EB5A67','#FFF0F1','#FFE0E4'),('Farming','farming','#3AA63B','#F1F9EC','#E0F3DC'),
('Money','money','#F4A000','#FFF8E7','#FFEDC7'),('States','state','#206BE1','#F0F6FF','#DFEAFE')]

ICONS={
'home':'<path d="M3 11 12 4l9 7v10h-6v-6H9v6H3z"/>',
'grid':'<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
'heart':'<path d="M20 5c-2-3-6-3-8 0-2-3-6-3-8 0-3 5 1 9 8 15 7-6 11-10 8-15Z"/>',
'settings':'<path d="m10 2 4 0 .5 2.4 2 1 2.2-1 2.4 3.2-1.6 1.8.3 2.5 2 1.5-1.2 3.8-2.5-.1-1.6 1.8.2 2.4-4 1-1.2-2.1-2.2-.7-2.1 1.3-3-2.9 1.4-2.2-.1-2.2-2.1-1.3 1-3.9 2.5-.2 1.7-1.6Z"/><circle cx="12" cy="12" r="3"/>',
'search':'<circle cx="10" cy="10" r="6"/><path d="m15 15 6 6"/>',
'chevron':'<path d="m9 5 7 7-7 7"/>',
'down':'<path d="m5 9 7 7 7-7"/>',
'back':'<path d="m14 5-7 7 7 7"/>',
'arrow':'<path d="M3 12h18m-7-7 7 7-7 7"/>',
'info':'<circle cx="12" cy="12" r="9"/><path d="M12 10v7M12 7v.2"/>',
'travel':'<rect x="5" y="2" width="14" height="17" rx="4"/><path d="M5 13h14M8 22l3-3m5 0 3 3M9 7h6"/><circle cx="8" cy="16" r=".7"/><circle cx="16" cy="16" r=".7"/>',
'document':'<path d="M6 2h9l5 5v15H6z"/><path d="M15 2v5h5M9 12h8m-8 4h8"/>',
'jobs':'<rect x="2" y="8" width="20" height="13" rx="2"/><path d="M8 8V5h8v3M2 13h20m-11 0v3h2v-3"/>',
'exams':'<path d="m2 9 10-5 10 5-10 5zM5 12v5c4 3 10 3 14 0v-5m3-3v7"/>',
'health':'<path d="M12 21C6 16 3 13 3 9c0-5 6-7 9-3 3-4 9-2 9 3 0 4-3 7-9 12Z"/><path d="M12 8v8m-4-4h8"/>',
'farming':'<path d="M12 22V10M12 16C3 15 3 7 4 6c6 0 8 4 8 8M12 12c0-7 5-10 9-9 1 5-1 9-9 11"/>',
'money':'<ellipse cx="8" cy="6" rx="6" ry="3"/><path d="M2 6v10c0 4 12 4 12 0V6M2 11c0 4 12 4 12 0M16 12c4 1 6 0 6-2v8c-2 3-6 3-9 2"/>',
'state':'<path d="M12 22S4 14 4 10a8 8 0 1 1 16 0c0 4-8 12-8 12Z"/><circle cx="12" cy="10" r="3"/>',
'cloud':'<path d="M6 18h13a4 4 0 0 0 .5-8A7 7 0 0 0 6 9a4.5 4.5 0 0 0 0 9Z"/><path d="M9 13h6m-6 3h4"/>',
'share':'<circle cx="5" cy="12" r="2"/><circle cx="19" cy="5" r="2"/><circle cx="19" cy="19" r="2"/><path d="m7 11 10-5m-10 8 10 4"/>',
'globe':'<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c-6 5-6 13 0 18M12 3c6 5 6 13 0 18"/>',
'flag':'<path d="M5 22V3m0 1c5-2 8 3 14 0v11c-5 3-9-2-14 0"/>',
'check':'<path d="m4 12 5 5L20 6"/>',
'pin':'<path d="M12 22s-8-8-8-12a8 8 0 0 1 16 0c0 4-8 12-8 12Z"/><circle cx="12" cy="10" r="3"/>',
'calendar':'<rect x="3" y="5" width="18" height="17" rx="2"/><path d="M8 2v6m8-6v6M3 11h18"/>',
'refresh':'<path d="M20 10a8 8 0 0 0-14-4L3 9m0-6v6h6M4 14a8 8 0 0 0 14 4l3-3m0 6v-6h-6"/>',
'moon':'<path d="M19 15a9 9 0 0 1-10-10 9 9 0 1 0 10 10Z"/>',
'language':'<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c-6 5-6 13 0 18M12 3c6 5 6 13 0 18"/>',
'bookmark':'<path d="M6 3h12v19l-6-4-6 4z"/>',
}

class Page:
    def __init__(self,dark=False):
        self.dark=dark
        self.bg='#0E1913' if dark else '#FFFDFC'
        self.surface='#192B24' if dark else '#FFFFFF'
        self.text='#ECF4EE' if dark else '#15203A'
        self.muted='#B0C1B8' if dark else '#5B6663'
        self.green='#69E0AA' if dark else '#057B46'
        self.border='#34493D' if dark else '#DAE2DD'
        self.pill='#284C3C' if dark else '#E0F4E2'
        self.s=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">',
                f'<rect width="{W}" height="{H}" fill="{self.bg}"/>']
    def rect(self,x,y,w,h,fill=None,r=0,stroke=None,sw=1):
        self.s.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{r}" fill="{fill or self.surface}" stroke="{stroke or "none"}" stroke-width="{sw}"/>')
    def path(self,d,fill='none',stroke='none',sw=1):
        self.s.append(f'<path d="{d}" fill="{fill}" stroke="{stroke}" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round"/>')
    def text_(self,text,x,y,size=14,weight=500,color=None,anchor='start',letter_spacing=0):
        content=html.escape(str(text),quote=False)
        self.s.append(f'<text x="{x}" y="{y}" font-family="Inter,DejaVu Sans,Arial,sans-serif" font-size="{size}" font-weight="{weight}" fill="{color or self.text}" text-anchor="{anchor}" letter-spacing="{letter_spacing}">{content}</text>')
    def icon(self,name,x,y,size=24,color=None,sw=2):
        self.s.append(f'<g transform="translate({x},{y}) scale({size/24})" fill="none" stroke="{color or self.green}" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round">{ICONS.get(name,ICONS["info"])}</g>')
    def pill_(self,text,x,y,w,fill=None,color=None,h=26):
        self.rect(x,y,w,h,fill or self.pill,h/2)
        self.text_(text,x+w/2,y+h/2+4,11,650,color or self.green,'middle')
    def brand(self,x,y,size=48):
        s=size
        self.path(f'M{x+s*.04},{y+s*.39} C{x+s*.2},{y+s*.05} {x+s*.48},{y+s*.06} {x+s*.97},{y+s*.06} C{x+s*.76},{y+s*.20} {x+s*.53},{y+s*.22} {x+s*.44},{y+s*.43} L{x+s*.44},{y+s*.55} C{x+s*.19},{y+s*.46} {x+s*.14},{y+s*.73} {x+s*.14},{y+s*.75} L{x+s*.04},{y+s*.75}Z','#FF981F')
        self.path(f'M{x+s*.18},{y+s*.77} C{x+s*.28},{y+s*.55} {x+s*.51},{y+s*.61} {x+s*.96},{y+s*.46} L{x+s*.96},{y+s*.72} C{x+s*.78},{y+s*.94} {x+s*.49},{y+s*.95} {x+s*.18},{y+s*.95}Z','#087A45')
    def status(self):
        self.text_('10:30',23,29,13,650)
        self.path('M351 19l7-7 7 7z',self.text)
        self.rect(374,12,6,15,self.text,1)
        self.rect(385,12,6,15,self.text,1)
        self.text_('92%',398,28,13,650)
    def corner(self):
        self.path('M0 95 Q35 48 172 50 Q120 81 71 74 L0 138Z','#FFAC3A')
        self.path('M450 126 Q416 180 375 240 L450 240Z','#81C45C')
        self.path('M450 182 Q419 208 398 240 L450 240Z','#4CA747')
    def banner(self,y,title,body,color='#078A4B',fill=None,height=91):
        fill=fill or ('#233B30' if self.dark else '#E9F4E9')
        self.rect(17,y,416,height,fill,17)
        self.icon('info',30,y+21,26,color)
        self.text_(title,70,y+30,14,750)
        for i,line in enumerate(body.split('|')): self.text_(line,70,y+51+i*18,11,450,self.muted)
    def search(self,y,placeholder='Find a service, exam or app',w=294,x=17):
        self.rect(x,y,w,55,self.surface,18,self.border,1.2)
        self.icon('search',x+13,y+16,24,self.text)
        self.text_(placeholder,x+49,y+34,13,450,self.muted)
    def state(self,y,x=322,w=110):
        self.rect(x,y,w,55,'#223E2E' if self.dark else '#F0F7EC',18,self.border)
        self.icon('pin',x+9,y+17,20,self.green)
        self.text_('All India',x+35,y+33,12,700)
        self.icon('down',x+w-20,y+21,14,self.text)
    def tile(self,x,y,name,icon,color,bg,ed,w=97,h=110):
        self.rect(x,y,w,h,('#20352C' if self.dark else bg),21)
        self.icon(icon,x+w/2-21,y+18,42,color,2.5)
        self.text_(name,x+w/2,y+95,13,750,anchor='middle')
    def iconbox(self,x,y,key='travel',bg='#087D47',color='white',size=55):
        self.rect(x,y,size,size,bg,15)
        self.icon(key,x+11,y+11,size-22,color,2.5)
    def service(self,y,name,desc,key='travel',badge='App',bg=None,icon_color='white',h=87):
        self.rect(17,y,416,h,self.surface,17,self.border)
        b=bg or ('#057D46' if key=='travel' else '#6632CA' if key=='cloud' else '#0764D6' if key=='exams' else '#2B7D5B')
        self.iconbox(29,y+15,key,b,icon_color,56)
        self.text_(name,97,y+29,18,800)
        # don't crowd badges over the name on small viewport
        if badge:self.pill_(badge,343,y+16,67,('#254532' if self.dark else '#DFF4E3') if badge=='App' else ('#293F60' if self.dark else '#E5F0FF'),self.green if badge=='App' else '#2374D0',24)
        for i,line in enumerate(desc.split('|')):
            self.text_(line,97,y+51+i*16,11.5,430,self.muted)
        self.icon('chevron',407,y+46,16,self.text)
    def bottom(self,active='Home'):
        self.rect(0,902,450,98,self.surface,26)
        nav=[('Home','home'),('Categories','grid'),('Favourites','heart'),('Settings','settings')]
        for i,(name,icon) in enumerate(nav):
            x=16+i*110
            if name==active:self.rect(x+16,915,75,43,self.pill,20)
            self.icon(icon,x+40,926,24,self.green if name==active else self.muted)
            self.text_(name,x+53,979,12,750 if name==active else 500,self.green if name==active else self.text,'middle')
        self.rect(179,994,92,4,self.muted,3)
    def finish(self,fn):
        self.s.append('</svg>')
        svg=''.join(self.s)
        cairosvg.svg2png(bytestring=svg.encode(),write_to=str(OUT/fn),output_width=W*2,output_height=H*2)

def home(dark):
    p=Page(dark);p.status();p.corner();p.brand(20,84,55)
    p.text_('BharatSeva Hub',87,117,29,820,color=p.text if dark else '#063F2A')
    p.text_('U N O F F I C I A L   D I R E C T O R Y',90,139,10,700,p.muted)
    p.icon('info',395,99,22,p.green)
    p.text_('Find official government apps and websites for',24,188,16,470)
    p.text_('travel, documents, jobs, exams, schemes and more.',24,214,16,470)
    p.search(235,placeholder='Find a service, exam or app');p.state(235)
    for i,(name,key,col,lo,hi) in enumerate(TILES):
        p.tile(17+(i%4)*105,303+(i//4)*112,name,key,col,lo,hi,99,105)
    p.text_('Useful now',17,565,24,850)
    p.text_('See all  →',347,564,14,800,p.green)
    p.service(588,'RailOne','Integrated railway app for tickets,|train enquiries and railway help.','travel','App',h=80)
    p.service(678,'DigiLocker','Access and store your important|documents securely online.','cloud','App',h=80)
    p.service(768,'NTA Exam Portal','Official pages for JEE, NEET, CUET|and other national examinations.','exams','Website',h=80)
    p.rect(17,858,416,43,'#284535' if dark else '#E8F4E7',14)
    p.icon('info',30,868,22,p.green);p.text_('Unofficial directory. Not affiliated with any government body.',64,876,11,650)
    p.text_('We only link to official apps and sites.',64,891,11,500,p.muted)
    p.bottom('Home');p.finish(f'02_home_{"dark" if dark else "light"}.png')

def splash(dark):
    p=Page(dark);p.status();p.corner()
    p.brand(175,181,100)
    p.text_('BharatSeva Hub',225,329,29,850,anchor='middle')
    p.text_('UNOFFICIAL DIRECTORY',225,357,13,700,p.muted,'middle',2.4)
    p.text_('Find the right official services, faster.',225,397,16,500,p.muted,'middle')
    p.rect(22,515,406,246,p.surface,20,p.border)
    p.icon('info',42,542,26,p.green);p.text_('Before you begin',81,564,20,800)
    for j,l in enumerate(['Unofficial directory. Not affiliated with', 'any government body. We only link to', 'official apps and sites.']):p.text_(l,42,614+j*26,15,500)
    p.text_('Verify details on the publisher’s own site.',42,719,12,450,p.muted)
    p.rect(22,782,406,58,p.green,15);p.text_('I understand',225,819,16,750,'#122920' if dark else 'white','middle')
    p.text_('No login · No ads · Works offline',225,874,12,500,p.muted,'middle');p.rect(179,994,92,4,p.muted,3)
    p.finish(f'01_splash_disclaimer_{"dark" if dark else "light"}.png')

def header(p,title,subtitle,key='home',color='#087A45'):
    p.status();p.icon('back',19,69,23,p.green)
    p.text_(title,24,141,29,850);p.text_(subtitle,24,165,13,460,p.muted)
    p.rect(369,96,61,61,('#284335' if p.dark else '#EDF7EC'),19)
    p.icon(key,386,113,28,color)

def category(dark):
    p=Page(dark);header(p,'Travel services','Rail, road, metro and more','travel')
    p.banner(196,'Always open the official source','These services belong to their publishers.|We only help you find them.',height=86)
    p.search(304,'Search travel services…',416)
    p.pill_('All',17,385,58);p.pill_('Apps',84,385,65,p.surface,p.muted);p.pill_('Websites',160,385,94,p.surface,p.muted)
    services=[('RailOne','Book tickets and check train status.','travel','App'),('IRCTC Rail Connect','Railway reserved seat booking.','travel','App'),
              ('mParivahan','Vehicle and licence services.','state','App'),('Delhi Metro Sarthi','Metro routes and travel tools.','travel','App'),
              ('Digi Yatra','Airport travel services.','state','App')]
    for i,(name,descr,key,badge) in enumerate(services):p.service(440+i*94,name,descr,key,badge)
    p.bottom('Categories');p.finish(f'03_category_list_{"dark" if dark else "light"}.png')

def details(dark):
    p=Page(dark);header(p,'Service details','Verify the source before continuing','info')
    p.rect(17,192,416,122,p.surface,18,p.border)
    p.iconbox(32,214,'travel','#047B46','white',76)
    p.text_('RailOne',126,247,24,850);p.pill_('App',127,261,54)
    p.text_('Centre for Railway Information',126,303,12,460,p.muted)
    p.banner(335,'Why this is helpful','Book tickets and find train enquiries|in one railway app.',height=103)
    p.rect(17,455,416,112,p.surface,16,p.border)
    p.text_('Status',35,489,14,500,p.muted);p.pill_('Listed as live',316,469,103)
    p.path('M34 515h383','none',p.border)
    p.text_('Last verified',35,545,13,500,p.muted);p.text_('12 Nov 2026',336,545,12,700)
    p.rect(17,590,416,61,p.green,15);p.icon('arrow',104,609,23,'#10271D' if dark else 'white')
    p.text_('Open app / Play Store',239,628,16,780,'#10271D' if dark else 'white','middle')
    p.rect(17,668,200,58,p.surface,14,p.border);p.icon('bookmark',67,685,23,p.green);p.text_('Save',124,704,14,750)
    p.rect(228,668,205,58,p.surface,14,p.border);p.icon('share',275,685,23,p.green);p.text_('Share',329,704,14,750)
    p.rect(17,743,416,61,p.surface,15,p.border);p.icon('info',92,763,23,p.green);p.text_('Report broken link',229,783,14,750,anchor='middle')
    p.banner(827,'Unofficial directory','Always check the official destination.',height=69)
    p.bottom('Categories');p.finish(f'04_item_detail_{"dark" if dark else "light"}.png')

def exams(dark):
    p=Page(dark);header(p,'Exam links','Official notifications and result pages','exams','#6732B9')
    p.banner(194,'Check the official source','No unofficial answer-key mirrors.|Dates shown are not live alerts.', '#6C3AC2', height=90)
    p.search(309,'Search JEE, NEET, CUET, GATE…',416)
    p.pill_('All exams',17,385,96);p.pill_('NTA',121,385,62,p.surface,p.muted);p.pill_('UPSC',192,385,66,p.surface,p.muted);p.pill_('SSC',269,385,61,p.surface,p.muted)
    rows=[('JEE Main Official','Official NTA examination website.','exams'),('NEET UG Official','Candidate notices and admission info.','exams'),
          ('CUET UG Official','Admissions and updated notices.','exams'),('GATE 2027 Official','Organizing institute portal.','exams'),('UPSC','Official UPSC examination updates.','jobs')]
    for i,(name,desc,icon) in enumerate(rows):p.service(437+i*93,name,desc,icon,'Website')
    p.bottom('Categories');p.finish(f'05_exam_links_{"dark" if dark else "light"}.png')

def jobs(dark):
    p=Page(dark);header(p,'Jobs & results','Find notices at their original source','jobs','#EB8B00')
    p.rect(17,206,416,58,'#22392E' if dark else '#F0F6EF',18)
    p.rect(22,211,199,48,p.surface,15);p.text_('Jobs',122,241,15,750,p.green,'middle');p.text_('Results',327,241,15,600,p.muted,'middle')
    p.banner(290,'Important','These are official portal links, not|real-time vacancy or result alerts.','#E68D10',height=89)
    p.search(403,'Search jobs, UPSC, SSC, states…',416)
    rows=[('UPSC','Recruitment notices and examinations.','jobs'),('SSC','Staff Selection Commission notices.','jobs'),
          ('National Career Service','Job listings and careers portal.','jobs'),('Railway recruitment boards','Official railway recruitment notices.','travel')]
    for i,(name,desc,icon) in enumerate(rows):p.service(484+i*100,name,desc,icon,'Website')
    p.bottom('Categories');p.finish(f'06_jobs_results_{"dark" if dark else "light"}.png')

def settings(dark):
    p=Page(dark);header(p,'Settings','Make the directory yours','settings')
    p.text_('Preferences',17,215,20,790)
    cards=[(240,'Language','Service descriptions in English and Hindi','language','#2775D4'),
           (380,'Appearance','Choose your preferred theme','moon','#9352C8'),
           (520,'Your state','National and selected state services','state','#246EDB'),
           (660,'Refresh directory','Works with the saved offline catalogue','refresh','#087A45')]
    for y,name,desc,ic,col in cards:
        p.rect(17,y,416,124,p.surface,17,p.border)
        p.rect(29,y+16,46,46,'#2C4137' if dark else '#EDF6F0',13)
        p.icon(ic,40,y+27,23,col)
        p.text_(name,90,y+38,16,780);p.text_(desc,90,y+58,11,450,p.muted)
        if name=='Language':
            p.pill_('English',30,y+78,97);p.pill_('हिन्दी',136,y+78,76,p.surface,p.muted)
        elif name=='Appearance':
            p.pill_('System',30,y+78,89);p.pill_('Light',126,y+78,76,p.surface,p.muted);p.pill_('Dark',209,y+78,75,p.surface,p.muted)
        elif name=='Your state':p.state(y+69,30,239)
        else:p.pill_('Check for updates',30,y+77,165,p.surface,p.muted)
    p.banner(801,'About BharatSeva Hub','Unofficial directory. Not affiliated|with any government body.',height=88)
    p.bottom('Settings');p.finish(f'07_settings_{"dark" if dark else "light"}.png')

def main():
    for dark in (False,True):
        splash(dark);home(dark);category(dark);details(dark);exams(dark);jobs(dark);settings(dark)
    from PIL import Image,ImageDraw,ImageFont
    files=[OUT/f'{i:02}_{name}_{mode}.png' for mode in ('light','dark') for i,name in
           enumerate(('splash_disclaimer','home','category_list','item_detail','exam_links','jobs_results','settings'),1)]
    TW,TH=450,1000
    overview=Image.new('RGB',(7*TW,2*TH),(234,241,235))
    for i,file in enumerate(files):overview.paste(Image.open(file).convert('RGB').resize((TW,TH)),((i%7)*TW,(i//7)*TH))
    overview.save(HERE/'screen_overview.png',optimize=True)
    print('Generated 14 screens and contact sheet:',HERE/'screen_overview.png')

if __name__=='__main__':main()
