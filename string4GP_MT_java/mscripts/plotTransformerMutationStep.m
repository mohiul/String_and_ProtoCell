clear;
fileLoc = 'C:\Users\mohiu\PhdResearch\Protocell\results\ratioXoMu-2\';

transf_c0_m100 = dlmread(strcat([fileLoc, 'transformer_c0_m100']), '\t');
transf_c20_m80 = dlmread(strcat([fileLoc, 'transformer_c20_m80']), '\t');
transf_c80_m20 = dlmread(strcat([fileLoc, 'transformer_c80_m20']), '\t');
transf_c100_m0 = dlmread(strcat([fileLoc, 'transformer_c100_m0']), '\t');

max_indx = 480;

transf_c0_m100 = transf_c0_m100(:, 1:max_indx);
transf_c20_m80 = transf_c20_m80(:, 1:max_indx);
transf_c80_m20 = transf_c80_m20(:, 1:max_indx);
transf_c100_m0 = transf_c100_m0(:, 1:max_indx);

m_transf_c0_m100 = mean(transf_c0_m100,1);
m_transf_c20_m80 = mean(transf_c20_m80,1);
m_transf_c80_m20 = mean(transf_c80_m20,1);
m_transf_c100_m0 = mean(transf_c100_m0,1);

indices = 1:max_indx;
plot(indices, m_transf_c0_m100,'-', ...
    indices, m_transf_c20_m80, '-.', ...
    indices, m_transf_c80_m20, '-.', ...
    indices, m_transf_c100_m0, '-.');
title('Evolution of a Transformer');
xlabel('Number of Generations');
ylabel('Average of 30 executions');
legend('c0-m100', 'c20-m80', 'c80-m20', 'c100-m0');
