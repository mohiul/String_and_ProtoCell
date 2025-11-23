clear;
fileLoc = 'C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_12_14\txt\';

trans_c0_m100 = dlmread(strcat([fileLoc, 'translator_c0_m100']), '\t');
trans_c20_m80 = dlmread(strcat([fileLoc, 'translator_c20_m80']), '\t');
trans_c50_m50 = dlmread(strcat([fileLoc, 'translator_c50_m50']), '\t');
trans_c80_m20 = dlmread(strcat([fileLoc, 'translator_c80_m20']), '\t');
trans_c100_m0 = dlmread(strcat([fileLoc, 'translator_c100_m0']), '\t');

trans_c0_m100 = 1 - trans_c0_m100./trans_c0_m100(:,1);
trans_c20_m80 = 1 - trans_c20_m80./trans_c20_m80(:,1);
trans_c50_m50 = 1 - trans_c50_m50./trans_c50_m50(:,1);
trans_c80_m20 = 1 - trans_c80_m20./trans_c80_m20(:,1);
trans_c100_m0 = 1 - trans_c100_m0./trans_c100_m0(:,1);

m_trans_c0_m100 = mean(trans_c0_m100,1);
m_trans_c20_m80 = mean(trans_c20_m80,1);
m_trans_c50_m50 = mean(trans_c50_m50,1);
m_trans_c80_m20 = mean(trans_c80_m20,1);
m_trans_c100_m0 = mean(trans_c100_m0,1);

indices = 1:10000;
plot(indices, m_trans_c0_m100,'-', ...
    indices, m_trans_c20_m80, '.-', ...
    indices, m_trans_c50_m50, '.', ...
    indices, m_trans_c80_m20, '--', ...
    indices, m_trans_c100_m0, '-.');
title('Evolution of a Translator: Crossover vs Mutation Ratio');
xlabel('Number of Generations');
ylabel('Average of 50 executions');
legend('Crossover:0% Mutation:100%', ...
    'Crossover:20% Mutation:80%', ...
    'Crossover:50% Mutation:50%', ...
    'Crossover:80% Mutation:20%', ...
    'Crossover:100% Mutation:0%');
